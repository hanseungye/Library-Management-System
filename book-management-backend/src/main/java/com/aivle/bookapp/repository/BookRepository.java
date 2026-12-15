package com.aivle.bookapp.repository;

import com.aivle.bookapp.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookRepository
        extends JpaRepository<Book, Long> {

    // 기존 전체 도서 조회
    List<Book> findAllByOrderByCreatedAtDesc();

    // 로그인한 회원의 도서 목록 조회
    List<Book> findAllByMember_IdOrderByCreatedAtDesc(
            Long memberId
    );

    // 로그인한 회원의 특정 도서 조회
    Optional<Book> findByIdAndMember_Id(
            Long id,
            Long memberId
    );
}