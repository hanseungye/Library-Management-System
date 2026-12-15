package com.aivle.bookapp.controller;

import com.aivle.bookapp.dto.BookCreateRequest;
import com.aivle.bookapp.dto.BookResponse;
import com.aivle.bookapp.dto.BookUpdateRequest;

import com.aivle.bookapp.service.BookService;

import com.aivle.bookapp.config.SessionKeys;
import com.aivle.bookapp.exception.BusinessException;
import com.aivle.bookapp.exception.ErrorCode;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;


    // ==================================================
    // 01. 전체 도서 목록 조회
    // ==================================================

    @GetMapping("/api/books")
    public List<BookResponse> getBooks() {

        return bookService.getBooks();
    }


    // ==================================================
    // 02. 특정 도서 상세 조회
    // ==================================================

    @GetMapping("/api/books/{id}")
    public BookResponse getBook(
            @PathVariable Long id
    ) {

        return bookService.getBook(id);
    }


    // ==================================================
    // 03. 도서 등록
    // ==================================================

    @PostMapping("/api/books")
    public ResponseEntity<BookResponse> createBook(
            @Valid @RequestBody BookCreateRequest request,
            HttpServletRequest httpRequest
    ) {

        // 로그인한 회원 ID 추출
        Long memberId = getSessionMemberId(httpRequest);

        // 회원과 도서 연결
        BookResponse saved = bookService.createBook(
                memberId,
                request
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(saved);
    }


    // ==================================================
    // 04. 도서 수정
    // ==================================================

    @PatchMapping("/api/books/{id}")
    public BookResponse updateBook(
            @PathVariable Long id,
            @Valid @RequestBody BookUpdateRequest request,
            HttpServletRequest httpRequest
    ) {

        // 로그인한 회원 ID 추출
        Long memberId = getSessionMemberId(httpRequest);

        // 소유권 검증 후 도서 수정
        return bookService.updateBook(
                id,
                memberId,
                request
        );
    }


    // ==================================================
    // 05. 도서 삭제
    // ==================================================

    @DeleteMapping("/api/books/{id}")
    public ResponseEntity<Void> deleteBook(
            @PathVariable Long id,
            HttpServletRequest httpRequest
    ) {

        // 로그인한 회원 ID 추출
        Long memberId = getSessionMemberId(httpRequest);

        // 소유권 검증 후 도서 삭제
        bookService.deleteBook(id, memberId);

        return ResponseEntity.noContent().build();
    }


    // ==================================================
    // 06. 로그인 회원의 도서 목록 조회 (추가)
    // ==================================================

    @GetMapping("/api/books/my")
    public List<BookResponse> getMyBooks(
            HttpServletRequest httpRequest
    ) {

        Long memberId = getSessionMemberId(httpRequest);

        return bookService.getBooks(memberId);
    }


    // ==================================================
    // 07. 세션 회원 ID 추출 및 인증 검증 (추가)
    // ==================================================

    private Long getSessionMemberId(
            HttpServletRequest request
    ) {

        HttpSession session = request.getSession(false);

        // 세션이 없는 경우
        if (session == null) {

            throw new BusinessException(
                    ErrorCode.UNAUTHORIZED
            );
        }

        Object memberId = session.getAttribute(
                SessionKeys.MEMBER_ID
        );

        // 로그인 정보가 없는 경우
        if (!(memberId instanceof Long id)) {

            throw new BusinessException(
                    ErrorCode.UNAUTHORIZED
            );
        }

        return id;
    }
}