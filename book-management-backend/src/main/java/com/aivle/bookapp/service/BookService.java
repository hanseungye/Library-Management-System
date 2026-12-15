package com.aivle.bookapp.service;

import com.aivle.bookapp.dto.BookCreateRequest;
import com.aivle.bookapp.dto.BookUpdateRequest;
import com.aivle.bookapp.dto.BookResponse;

import com.aivle.bookapp.entity.Book;
import com.aivle.bookapp.entity.Member;
import com.aivle.bookapp.entity.ContentSource;

import com.aivle.bookapp.repository.BookRepository;
import com.aivle.bookapp.repository.MemberRepository;

import com.aivle.bookapp.exception.BookNotFoundException;
import com.aivle.bookapp.exception.BusinessException;
import com.aivle.bookapp.exception.ErrorCode;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookService {

    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;


    // ==================================================
    // 01. 전체 도서 목록 조회
    // ==================================================

    public List<BookResponse> getBooks() {

        return bookRepository
                .findAllByOrderByCreatedAtDesc()
                .stream()
                .map(BookResponse::from)
                .toList();
    }


    // ==================================================
    // 02. 회원별 도서 목록 조회 (추가)
    // ==================================================

    public List<BookResponse> getBooks(Long memberId) {

        validateMember(memberId);

        return bookRepository
                .findAllByMember_IdOrderByCreatedAtDesc(memberId)
                .stream()
                .map(BookResponse::from)
                .toList();
    }


    // ==================================================
    // 03. 특정 도서 상세 조회
    // ==================================================

    public BookResponse getBook(Long id) {

        Book book = findBookById(id);

        return BookResponse.from(book);
    }


    // ==================================================
    // 04. 도서 등록
    // ==================================================

    @Transactional
    public BookResponse createBook(
            Long memberId,
            BookCreateRequest request
    ) {

        // 로그인한 회원 조회
        Member member = validateMember(memberId);

        Book book = new Book();

        // 회원과 도서 연관관계 연결 (추가)
        book.setMember(member);

        // 필수 도서 정보
        book.setTitle(request.title().trim());
        book.setAuthor(request.author().trim());
        book.setContent(request.content().trim());

        // 표지 및 외부 도서 정보
        if (request.coverImageUrl() != null) {
            book.setCoverImageUrl(request.coverImageUrl());
        }

        if (request.coverSource() != null) {
            book.setCoverSource(request.coverSource());
        }

        if (request.contentSource() != null) {
            book.setContentSource(request.contentSource());
        }

        if (request.isbn() != null) {
            book.setIsbn(request.isbn());
        }

        if (request.sourceUrl() != null) {
            book.setSourceUrl(request.sourceUrl());
        }

        // 독서 기록
        book.setRating(request.rating());

        if (request.oneLineReview() != null) {
            book.setOneLineReview(
                    request.oneLineReview().trim()
            );
        }

        // 독서 상태 및 날짜 계산
        if (request.readingStatus() != null) {
            book.changeReadingStatus(
                    request.readingStatus()
            );
        }

        // 도서 저장 및 응답 DTO 반환
        return BookResponse.from(
                bookRepository.saveAndFlush(book)
        );
    }


    // ==================================================
    // 05. 도서 부분 수정
    // ==================================================

    @Transactional
    public BookResponse updateBook(
            Long id,
            Long memberId,
            BookUpdateRequest request
    ) {

        // 도서 조회 및 소유권 검증 (추가)
        Book book = findOwnedBook(id, memberId);

        // 제목 수정
        if (request.title() != null) {
            book.setTitle(request.title().trim());
        }

        // 저자 수정
        if (request.author() != null) {
            book.setAuthor(request.author().trim());
        }

        // 본문 수정 및 출처 변경
        if (request.content() != null) {

            String content = request.content().trim();

            if (!content.equals(book.getContent())) {

                book.setContent(content);
                book.setContentSource(ContentSource.USER);
            }
        }

        // 표지 이미지 수정
        if (request.coverImageUrl() != null) {
            book.setCoverImageUrl(
                    request.coverImageUrl()
            );
        }

        // 표지 출처 수정
        if (request.coverSource() != null) {
            book.setCoverSource(request.coverSource());
        }

        // 별점 수정
        if (request.rating() != null) {
            book.setRating(request.rating());
        }

        // 한줄평 수정
        if (request.oneLineReview() != null) {
            book.setOneLineReview(
                    request.oneLineReview().trim()
            );
        }

        // 독서 상태 변경
        if (request.readingStatus() != null
                && request.readingStatus()
                != book.getReadingStatus()) {

            book.changeReadingStatus(
                    request.readingStatus()
            );
        }

        // 수정된 도서 반환
        return BookResponse.from(
                bookRepository.saveAndFlush(book)
        );
    }


    // ==================================================
    // 06. 도서 삭제
    // ==================================================

    @Transactional
    public void deleteBook(
            Long id,
            Long memberId
    ) {

        // 도서 조회 및 소유권 검증 (추가)
        Book book = findOwnedBook(id, memberId);

        bookRepository.delete(book);
    }


    // ==================================================
    // 07. 공통 도서 조회 및 예외 처리
    // ==================================================

    private Book findBookById(Long id) {

        return bookRepository.findById(id)
                .orElseThrow(
                        () -> new BookNotFoundException(id)
                );
    }


    // ==================================================
    // 08. 회원 조회 및 인증 검증 (추가)
    // ==================================================

    private Member validateMember(Long memberId) {

        if (memberId == null) {
            throw new BusinessException(
                    ErrorCode.UNAUTHORIZED
            );
        }

        return memberRepository.findById(memberId)
                .orElseThrow(
                        () -> new BusinessException(
                                ErrorCode.UNAUTHORIZED
                        )
                );
    }


    // ==================================================
    // 09. 도서 소유권 검증 (추가)
    // ==================================================

    private Book findOwnedBook(
            Long bookId,
            Long memberId
    ) {

        validateMember(memberId);

        Book book = findBookById(bookId);

        // 도서 소유자가 없거나 로그인 회원과 다른 경우
        if (book.getMember() == null
                || !memberId.equals(
                        book.getMember().getId()
                )) {

            throw new BusinessException(
                    ErrorCode.FORBIDDEN
            );
        }

        return book;
    }
}