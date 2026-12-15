package com.aivle.bookapp;

import com.aivle.bookapp.entity.Book;
import com.aivle.bookapp.entity.Member;
import com.aivle.bookapp.entity.ReadingStatus;

import com.aivle.bookapp.repository.BookRepository;
import com.aivle.bookapp.repository.MemberRepository;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

// [수정] 테스트 전용 인메모리 DB
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:book-repository-test",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "kakao.rest-key="
})
@Transactional
class BookRepositoryTest {

    @Autowired
    BookRepository bookRepository;

    // [추가] 회원 Repository
    @Autowired
    MemberRepository memberRepository;

    // [추가] 비밀번호 해싱
    @Autowired
    PasswordEncoder passwordEncoder;

    // [추가] 실제 DB 조회 검증
    @Autowired
    EntityManager entityManager;

    private Member memberA;
    private Member memberB;


    // ==================================================
    // [추가] 테스트 회원 생성
    // ==================================================

    @BeforeEach
    void setUp() {

        String encodedPassword =
                passwordEncoder.encode("test1234");

        memberA = memberRepository.saveAndFlush(
                new Member(
                        "repository-a@example.com",
                        encodedPassword,
                        "회원A"
                )
        );

        memberB = memberRepository.saveAndFlush(
                new Member(
                        "repository-b@example.com",
                        encodedPassword,
                        "회원B"
                )
        );
    }


    // ==================================================
    // 테스트용 도서 생성
    // ==================================================

    private Book newBook(String title) {

        return newBook(title, memberA);
    }

    // [추가] 회원을 지정하여 도서 생성
    private Book newBook(String title, Member member) {

        Book book = new Book();

        book.setTitle(title);
        book.setAuthor("홍길동");
        book.setContent("테스트 내용");

        // 회원 연관관계 연결
        book.setMember(member);

        return book;
    }


    // ==================================================
    // TEST 01. 도서 저장
    // ==================================================

    @Test
    void 저장_Create() {

        Book saved = bookRepository.saveAndFlush(
                newBook("저장 테스트")
        );

        assertNotNull(saved.getId());
        assertNotNull(saved.getCreatedAt());
        assertNotNull(saved.getUpdatedAt());

        assertEquals("", saved.getCoverImageUrl());
        assertEquals("none", saved.getCoverSource().getValue());
        assertEquals("user", saved.getContentSource().getValue());
        assertEquals("unread", saved.getReadingStatus().getValue());

        // [추가] 영속성 컨텍스트 초기화
        entityManager.clear();

        Book found = bookRepository
                .findById(saved.getId())
                .orElseThrow();

        // [추가] 실제 DB에 저장된 회원 연관관계 검증
        assertNotNull(found.getMember());

        assertEquals(
                memberA.getId(),
                found.getMember().getId()
        );
    }


    // ==================================================
    // TEST 02. 도서 상세 조회
    // ==================================================

    @Test
    void 상세조회_Read() {

        Book saved = bookRepository.saveAndFlush(
                newBook("상세 테스트")
        );

        entityManager.clear();

        Optional<Book> found =
                bookRepository.findById(saved.getId());

        assertTrue(found.isPresent());

        assertEquals(
                "상세 테스트",
                found.get().getTitle()
        );
    }


    // ==================================================
    // TEST 03. 전체 도서 최신순 조회
    // ==================================================

    @Test
    void 목록조회_최신순() throws InterruptedException {

        bookRepository.saveAndFlush(
                newBook("먼저 등록")
        );

        Thread.sleep(10);

        bookRepository.saveAndFlush(
                newBook("나중 등록")
        );

        List<Book> books =
                bookRepository.findAllByOrderByCreatedAtDesc();

        assertEquals(2, books.size());

        assertEquals(
                "나중 등록",
                books.get(0).getTitle()
        );

        assertEquals(
                "먼저 등록",
                books.get(1).getTitle()
        );
    }


    // ==================================================
    // TEST 04. 도서 수정
    // ==================================================

    @Test
    void 수정_Update() {

        Book saved = bookRepository.saveAndFlush(
                newBook("수정 전")
        );

        saved.setTitle("수정 후");

        saved.changeReadingStatus(
                ReadingStatus.COMPLETED
        );

        bookRepository.saveAndFlush(saved);

        entityManager.clear();

        Book found = bookRepository
                .findById(saved.getId())
                .orElseThrow();

        assertEquals("수정 후", found.getTitle());

        assertEquals(
                "completed",
                found.getReadingStatus().getValue()
        );

        assertNotNull(found.getStartedAt());
        assertNotNull(found.getFinishedAt());

        // [추가] 수정 이후에도 기존 소유자 유지
        assertEquals(
                memberA.getId(),
                found.getMember().getId()
        );
    }


    // ==================================================
    // TEST 05. 도서 삭제
    // ==================================================

    @Test
    void 삭제_Delete() {

        Book saved = bookRepository.saveAndFlush(
                newBook("삭제 테스트")
        );

        Long bookId = saved.getId();
        Long memberId = memberA.getId();

        bookRepository.deleteById(bookId);
        bookRepository.flush();

        entityManager.clear();

        assertFalse(
                bookRepository.findById(bookId).isPresent()
        );

        // [추가] 도서 삭제 시 회원은 삭제되지 않아야 함
        assertTrue(
                memberRepository.existsById(memberId)
        );
    }


    // ==================================================
    // TEST 06. [신규] 회원별 도서 목록 조회
    // ==================================================

    @Test
    void 회원별_도서목록_조회() {

        bookRepository.saveAndFlush(
                newBook("회원 A의 첫 번째 도서", memberA)
        );

        bookRepository.saveAndFlush(
                newBook("회원 A의 두 번째 도서", memberA)
        );

        bookRepository.saveAndFlush(
                newBook("회원 B의 도서", memberB)
        );

        entityManager.clear();

        List<Book> booksA = bookRepository
                .findAllByMember_IdOrderByCreatedAtDesc(
                        memberA.getId()
                );

        List<Book> booksB = bookRepository
                .findAllByMember_IdOrderByCreatedAtDesc(
                        memberB.getId()
                );

        assertEquals(2, booksA.size());
        assertEquals(1, booksB.size());

        assertTrue(
                booksA.stream().allMatch(
                        book -> memberA.getId().equals(
                                book.getMember().getId()
                        )
                )
        );

        assertTrue(
                booksB.stream().allMatch(
                        book -> memberB.getId().equals(
                                book.getMember().getId()
                        )
                )
        );
    }


    // ==================================================
    // TEST 07. [신규] 회원별 도서 최신순 조회
    // ==================================================

    @Test
    void 회원별_도서목록_최신순()
            throws InterruptedException {

        bookRepository.saveAndFlush(
                newBook("회원 A 먼저 등록", memberA)
        );

        Thread.sleep(10);

        bookRepository.saveAndFlush(
                newBook("회원 A 나중 등록", memberA)
        );

        bookRepository.saveAndFlush(
                newBook("회원 B 도서", memberB)
        );

        List<Book> books = bookRepository
                .findAllByMember_IdOrderByCreatedAtDesc(
                        memberA.getId()
                );

        assertEquals(2, books.size());

        assertEquals(
                "회원 A 나중 등록",
                books.get(0).getTitle()
        );

        assertEquals(
                "회원 A 먼저 등록",
                books.get(1).getTitle()
        );
    }


    // ==================================================
    // TEST 08. [신규] 본인 도서 조회
    // ==================================================

    @Test
    void 도서ID와_회원ID가_일치하면_조회된다() {

        Book saved = bookRepository.saveAndFlush(
                newBook("회원 A의 도서", memberA)
        );

        Optional<Book> found = bookRepository
                .findByIdAndMember_Id(
                        saved.getId(),
                        memberA.getId()
                );

        assertTrue(found.isPresent());

        assertEquals(
                saved.getId(),
                found.get().getId()
        );

        assertEquals(
                memberA.getId(),
                found.get().getMember().getId()
        );
    }


    // ==================================================
    // TEST 09. [신규] 다른 회원 ID 조회 차단
    // ==================================================

    @Test
    void 도서ID와_회원ID가_일치하지_않으면_조회되지_않는다() {

        Book saved = bookRepository.saveAndFlush(
                newBook("회원 A의 도서", memberA)
        );

        Optional<Book> found = bookRepository
                .findByIdAndMember_Id(
                        saved.getId(),
                        memberB.getId()
                );

        assertTrue(found.isEmpty());
    }


    // ==================================================
    // TEST 10. [신규] 회원 없는 도서 저장 차단
    // ==================================================

    @Test
    void 회원이_없는_도서는_저장할_수_없다() {

        Book book = newBook("소유자 없는 도서");

        book.setMember(null);

        assertThrows(
                DataIntegrityViolationException.class,
                () -> bookRepository.saveAndFlush(book)
        );
    }
}