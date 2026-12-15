package com.aivle.bookapp.service;

import com.aivle.bookapp.dto.BookCreateRequest;
import com.aivle.bookapp.dto.BookUpdateRequest;
import com.aivle.bookapp.dto.BookResponse;

import com.aivle.bookapp.entity.Book;
import com.aivle.bookapp.entity.Member;
import com.aivle.bookapp.entity.ReadingStatus;
import com.aivle.bookapp.entity.CoverSource;
import com.aivle.bookapp.entity.ContentSource;

import com.aivle.bookapp.repository.BookRepository;
import com.aivle.bookapp.repository.MemberRepository;

import com.aivle.bookapp.exception.BookNotFoundException;
import com.aivle.bookapp.exception.BusinessException;
import com.aivle.bookapp.exception.ErrorCode;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:book-ownership-test",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "kakao.rest-key="
})
@Transactional
class BookOwnershipTest {

    @Autowired
    private BookService bookService;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EntityManager entityManager;

    private Member memberA;
    private Member memberB;


    // ==================================================
    // 공통 테스트 회원 생성
    // ==================================================

    @BeforeEach
    void setUp() {

        String encodedPassword =
                passwordEncoder.encode("test1234");

        memberA = memberRepository.saveAndFlush(
                new Member(
                        "owner-a@example.com",
                        encodedPassword,
                        "회원A"
                )
        );

        memberB = memberRepository.saveAndFlush(
                new Member(
                        "owner-b@example.com",
                        encodedPassword,
                        "회원B"
                )
        );
    }


    // ==================================================
    // 공통 도서 등록 요청
    // ==================================================

    private BookCreateRequest createRequest(String title) {

        return new BookCreateRequest(
                title,
                "테스트저자",
                "테스트 도서 내용",
                ReadingStatus.UNREAD,
                null,
                "",
                "",
                CoverSource.NONE,
                ContentSource.USER,
                "",
                ""
        );
    }


    // ==================================================
    // 공통 도서 등록
    // ==================================================

    private BookResponse createBook(
            Long memberId,
            String title
    ) {

        return bookService.createBook(
                memberId,
                createRequest(title)
        );
    }


    // ==================================================
    // 공통 도서 수정 요청
    // ==================================================

    private BookUpdateRequest updateRequest() {

        return new BookUpdateRequest(
                "수정된 도서",
                null,
                null,
                null,
                5,
                null,
                null,
                null
        );
    }


    // ==================================================
    // TEST 01. 도서 등록 시 회원 연결
    // ==================================================

    @Test
    @DisplayName("도서 등록 시 회원 ID가 외래키로 저장된다")
    void createBookWithMemberSuccess() {

        BookResponse response = createBook(
                memberA.getId(),
                "회원 A의 도서"
        );

        entityManager.flush();
        entityManager.clear();

        Book book = bookRepository
                .findById(response.id())
                .orElseThrow();

        assertThat(book.getMember())
                .isNotNull();

        assertThat(book.getMember().getId())
                .isEqualTo(memberA.getId());
    }


    // ==================================================
    // TEST 02. 회원별 도서 목록 조회
    // ==================================================

    @Test
    @DisplayName("회원별 도서 목록에는 본인의 도서만 조회된다")
    void getBooksByMemberSuccess() {

        BookResponse bookA = createBook(
                memberA.getId(),
                "회원 A의 도서"
        );

        BookResponse bookB = createBook(
                memberB.getId(),
                "회원 B의 도서"
        );

        assertThat(
                bookService.getBooks(memberA.getId())
        )
                .extracting(BookResponse::id)
                .containsExactly(bookA.id());

        assertThat(
                bookService.getBooks(memberB.getId())
        )
                .extracting(BookResponse::id)
                .containsExactly(bookB.id());
    }


    // ==================================================
    // TEST 03. 본인 도서 수정
    // ==================================================

    @Test
    @DisplayName("회원은 본인의 도서를 수정할 수 있다")
    void updateOwnedBookSuccess() {

        BookResponse book = createBook(
                memberA.getId(),
                "수정 전 도서"
        );

        BookResponse updated = bookService.updateBook(
                book.id(),
                memberA.getId(),
                updateRequest()
        );

        assertThat(updated.title())
                .isEqualTo("수정된 도서");

        assertThat(updated.rating())
                .isEqualTo(5);

        entityManager.clear();

        Book found = bookRepository
                .findById(book.id())
                .orElseThrow();

        assertThat(found.getMember().getId())
                .isEqualTo(memberA.getId());
    }


    // ==================================================
    // TEST 04. 다른 회원 도서 수정 차단
    // ==================================================

    @Test
    @DisplayName("다른 회원의 도서는 수정할 수 없다")
    void updateOtherMemberBookFailure() {

        BookResponse book = createBook(
                memberA.getId(),
                "회원 A의 도서"
        );

        assertThatThrownBy(() ->
                bookService.updateBook(
                        book.id(),
                        memberB.getId(),
                        updateRequest()
                )
        ).isInstanceOfSatisfying(
                BusinessException.class,
                exception -> assertThat(
                        exception.getErrorCode()
                ).isEqualTo(ErrorCode.FORBIDDEN)
        );

        // 기존 도서 정보가 변경되지 않았는지 검증
        entityManager.clear();

        Book found = bookRepository
                .findById(book.id())
                .orElseThrow();

        assertThat(found.getTitle())
                .isEqualTo("회원 A의 도서");
    }


    // ==================================================
    // TEST 05. 본인 도서 삭제
    // ==================================================

    @Test
    @DisplayName("회원은 본인의 도서를 삭제할 수 있다")
    void deleteOwnedBookSuccess() {

        BookResponse book = createBook(
                memberA.getId(),
                "삭제할 도서"
        );

        bookService.deleteBook(
                book.id(),
                memberA.getId()
        );

        bookRepository.flush();
        entityManager.clear();

        assertThat(
                bookRepository.existsById(book.id())
        ).isFalse();

        // 도서 삭제 시 회원 정보는 유지
        assertThat(
                memberRepository.existsById(memberA.getId())
        ).isTrue();
    }


    // ==================================================
    // TEST 06. 다른 회원 도서 삭제 차단
    // ==================================================

    @Test
    @DisplayName("다른 회원의 도서는 삭제할 수 없다")
    void deleteOtherMemberBookFailure() {

        BookResponse book = createBook(
                memberA.getId(),
                "회원 A의 도서"
        );

        assertThatThrownBy(() ->
                bookService.deleteBook(
                        book.id(),
                        memberB.getId()
                )
        ).isInstanceOfSatisfying(
                BusinessException.class,
                exception -> assertThat(
                        exception.getErrorCode()
                ).isEqualTo(ErrorCode.FORBIDDEN)
        );

        entityManager.clear();

        assertThat(
                bookRepository.existsById(book.id())
        ).isTrue();
    }


    // ==================================================
    // TEST 07. 회원 ID 없는 도서 등록 차단
    // ==================================================

    @Test
    @DisplayName("회원 ID가 없으면 도서를 등록할 수 없다")
    void createBookWithoutMemberFailure() {

        assertThatThrownBy(() ->
                createBook(null, "미로그인 도서")
        ).isInstanceOfSatisfying(
                BusinessException.class,
                exception -> assertThat(
                        exception.getErrorCode()
                ).isEqualTo(ErrorCode.UNAUTHORIZED)
        );
    }


    // ==================================================
    // TEST 08. 존재하지 않는 회원 차단
    // ==================================================

    @Test
    @DisplayName("존재하지 않는 회원은 도서를 등록할 수 없다")
    void createBookWithInvalidMemberFailure() {

        assertThatThrownBy(() ->
                createBook(
                        Long.MAX_VALUE,
                        "잘못된 회원 도서"
                )
        ).isInstanceOfSatisfying(
                BusinessException.class,
                exception -> assertThat(
                        exception.getErrorCode()
                ).isEqualTo(ErrorCode.UNAUTHORIZED)
        );
    }


    // ==================================================
    // TEST 09. 회원 ID 없는 도서 수정 차단
    // ==================================================

    @Test
    @DisplayName("회원 ID가 없으면 도서를 수정할 수 없다")
    void updateBookWithoutMemberFailure() {

        BookResponse book = createBook(
                memberA.getId(),
                "테스트 도서"
        );

        assertThatThrownBy(() ->
                bookService.updateBook(
                        book.id(),
                        null,
                        updateRequest()
                )
        ).isInstanceOfSatisfying(
                BusinessException.class,
                exception -> assertThat(
                        exception.getErrorCode()
                ).isEqualTo(ErrorCode.UNAUTHORIZED)
        );
    }


    // ==================================================
    // TEST 10. 존재하지 않는 도서 삭제
    // ==================================================

    @Test
    @DisplayName("존재하지 않는 도서는 삭제할 수 없다")
    void deleteBookNotFoundFailure() {

        assertThatThrownBy(() ->
                bookService.deleteBook(
                        Long.MAX_VALUE,
                        memberA.getId()
                )
        ).isInstanceOf(BookNotFoundException.class);
    }
}