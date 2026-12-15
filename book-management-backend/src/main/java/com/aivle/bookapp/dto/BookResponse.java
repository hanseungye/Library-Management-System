package com.aivle.bookapp.dto;

import com.aivle.bookapp.entity.Book;
import com.aivle.bookapp.entity.ContentSource;
import com.aivle.bookapp.entity.CoverSource;
import com.aivle.bookapp.entity.ReadingStatus;

import java.time.Instant;

/**
 * 도서 응답 DTO.
 * 기존 프론트엔드 JSON 필드와의 호환성을 유지하며,
 * 회원별 도서 소유권 검증을 위한 memberId를 반환한다.
 */
public record BookResponse(
        Long id,
        String title,
        String author,
        String content,
        ReadingStatus readingStatus,
        Integer rating,
        String oneLineReview,
        String coverImageUrl,
        CoverSource coverSource,
        ContentSource contentSource,
        String isbn,
        String sourceUrl,
        Instant startedAt,
        Instant finishedAt,
        Instant createdAt,
        Instant updatedAt,
        Long memberId
) {
    public static BookResponse from(Book book) {
        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getContent(),
                book.getReadingStatus(),
                book.getRating(),
                book.getOneLineReview(),
                book.getCoverImageUrl(),
                book.getCoverSource(),
                book.getContentSource(),
                book.getIsbn(),
                book.getSourceUrl(),
                book.getStartedAt(),
                book.getFinishedAt(),
                book.getCreatedAt(),
                book.getUpdatedAt(),
                book.getMember() != null
                        ? book.getMember().getId()
                        : null
        );
    }
}