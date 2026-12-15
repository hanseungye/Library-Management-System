package com.aivle.bookapp.service;

import com.aivle.bookapp.dto.BookResponse;
import com.aivle.bookapp.dto.BookUpdateRequest;
import com.aivle.bookapp.entity.*;
import com.aivle.bookapp.exception.BookNotFoundException;
import com.aivle.bookapp.repository.BookRepository;

// [추가] 회원 관련 import
import com.aivle.bookapp.repository.MemberRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.junit.jupiter.api.BeforeEach;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

import static org.assertj.core.api.Assertions.*;

// [수정] 테스트 전용 인메모리 DB 설정
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:book-update-test",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "kakao.rest-key="
})
@Transactional
class BookServiceUpdateTest {

    @Autowired
    BookService bookService;

    @Autowired
    BookRepository bookRepository;

    // [추가] 회원 Repository
    @Autowired
    MemberRepository memberRepository;

    // [추가] 비밀번호 해싱
    @Autowired
    PasswordEncoder passwordEncoder;

    // [추가] 테스트 회원
    private Member member;


    // ==================================================
    // [추가] 각 테스트 실행 전 회원 생성
    // ==================================================

    @BeforeEach
    void setUp() {

        member = memberRepository.saveAndFlush(
                new Member(
                        "book-test@example.com",
                        passwordEncoder.encode("test1234"),
                        "테스트회원"
                )
        );
    }


    // ==================================================
    // 준비 도우미
    // ==================================================

    private Book saveBook(
            ReadingStatus status,
            ContentSource contentSource
    ) {

        Book book = new Book();

        // [추가] 회원과 도서 연관관계 연결
        book.setMember(member);

        book.setTitle("원래 제목");
        book.setAuthor("저자");
        book.setContent("원래 내용");
        book.setContentSource(contentSource);
        book.changeReadingStatus(status);

        return bookRepository.saveAndFlush(book);
    }


    // 필요한 필드만 넣고 나머지는 null
    private BookUpdateRequest statusOnly(
            ReadingStatus status
    ) {

        return new BookUpdateRequest(
                null, null, null, status,
                null, null, null, null
        );
    }


    // ==================================================
    // TEST 01. 읽기 시작
    // ==================================================

    @Test
    void 읽기_시작하면_시작일만_기록된다() {

        Book book = saveBook(
                ReadingStatus.UNREAD,
                ContentSource.USER
        );

        // [수정] 회원 ID 추가
        BookResponse res = bookService.updateBook(
                book.getId(),
                member.getId(),
                statusOnly(ReadingStatus.READING)
        );

        assertThat(res.startedAt()).isNotNull();
        assertThat(res.finishedAt()).isNull();
    }


    // ==================================================
    // TEST 02. 완독 날짜 기록
    // ==================================================

    @Test
    void 완독하면_시작일은_유지되고_완료일이_기록된다() {

        Book book = saveBook(
                ReadingStatus.READING,
                ContentSource.USER
        );

        Instant startedAt = book.getStartedAt();

        BookResponse res = bookService.updateBook(
                book.getId(),
                member.getId(),
                statusOnly(ReadingStatus.COMPLETED)
        );

        assertThat(res.startedAt()).isEqualTo(startedAt);
        assertThat(res.finishedAt()).isNotNull();
    }


    // ==================================================
    // TEST 03. 바로 완독
    // ==================================================

    @Test
    void 바로_완독하면_시작일과_완료일이_모두_기록된다() {

        Book book = saveBook(
                ReadingStatus.UNREAD,
                ContentSource.USER
        );

        BookResponse res = bookService.updateBook(
                book.getId(),
                member.getId(),
                statusOnly(ReadingStatus.COMPLETED)
        );

        assertThat(res.startedAt()).isNotNull();
        assertThat(res.finishedAt()).isNotNull();
    }


    // ==================================================
    // TEST 04. 독서 상태 초기화
    // ==================================================

    @Test
    void 읽기_전으로_되돌리면_날짜가_모두_지워진다() {

        Book book = saveBook(
                ReadingStatus.COMPLETED,
                ContentSource.USER
        );

        BookResponse res = bookService.updateBook(
                book.getId(),
                member.getId(),
                statusOnly(ReadingStatus.UNREAD)
        );

        assertThat(res.startedAt()).isNull();
        assertThat(res.finishedAt()).isNull();
    }


    // ==================================================
    // TEST 05. 평점 변경 시 완료일 유지
    // ==================================================

    @Test
    void 완독한_책의_평점만_바꾸면_완료일은_그대로다() {

        Book book = saveBook(
                ReadingStatus.COMPLETED,
                ContentSource.USER
        );

        Instant finishedAt = book.getFinishedAt();

        BookUpdateRequest req = new BookUpdateRequest(
                null, null, null, null,
                5, null, null, null
        );

        BookResponse res = bookService.updateBook(
                book.getId(),
                member.getId(),
                req
        );

        assertThat(res.rating()).isEqualTo(5);
        assertThat(res.finishedAt()).isEqualTo(finishedAt);
    }


    // ==================================================
    // TEST 06. 동일 내용 출처 유지
    // ==================================================

    @Test
    void 같은_내용을_보내면_출처는_외부로_유지된다() {

        Book book = saveBook(
                ReadingStatus.UNREAD,
                ContentSource.EXTERNAL
        );

        BookUpdateRequest req = new BookUpdateRequest(
                null, null, "원래 내용", null,
                null, null, null, null
        );

        BookResponse res = bookService.updateBook(
                book.getId(),
                member.getId(),
                req
        );

        assertThat(res.contentSource())
                .isEqualTo(ContentSource.EXTERNAL);
    }


    // ==================================================
    // TEST 07. 내용 변경 시 출처 수정
    // ==================================================

    @Test
    void 내용을_수정하면_출처가_사용자로_바뀐다() {

        Book book = saveBook(
                ReadingStatus.UNREAD,
                ContentSource.EXTERNAL
        );

        BookUpdateRequest req = new BookUpdateRequest(
                null, null, "고친 내용", null,
                null, null, null, null
        );

        BookResponse res = bookService.updateBook(
                book.getId(),
                member.getId(),
                req
        );

        assertThat(res.content())
                .isEqualTo("고친 내용");

        assertThat(res.contentSource())
                .isEqualTo(ContentSource.USER);
    }


    // ==================================================
    // TEST 08. 부분 수정 및 공백 제거
    // ==================================================

    @Test
    void 제목만_보내면_제목만_바뀌고_공백은_제거된다() {

        Book book = saveBook(
                ReadingStatus.UNREAD,
                ContentSource.USER
        );

        BookUpdateRequest req = new BookUpdateRequest(
                "  새 제목  ", null, null, null,
                null, null, null, null
        );

        BookResponse res = bookService.updateBook(
                book.getId(),
                member.getId(),
                req
        );

        assertThat(res.title()).isEqualTo("새 제목");
        assertThat(res.author()).isEqualTo("저자");
        assertThat(res.content()).isEqualTo("원래 내용");

        assertThat(res.readingStatus())
                .isEqualTo(ReadingStatus.UNREAD);
    }


    // ==================================================
    // TEST 09. Auditing
    // ==================================================

    @Test
    void 수정하면_updatedAt만_갱신된다()
            throws InterruptedException {

        Book book = saveBook(
                ReadingStatus.UNREAD,
                ContentSource.USER
        );

        Instant createdAt = book.getCreatedAt();
        Instant updatedAt = book.getUpdatedAt();

        Thread.sleep(10);

        BookUpdateRequest req = new BookUpdateRequest(
                "새 제목", null, null, null,
                null, null, null, null
        );

        BookResponse res = bookService.updateBook(
                book.getId(),
                member.getId(),
                req
        );

        assertThat(res.createdAt()).isEqualTo(createdAt);
        assertThat(res.updatedAt()).isAfter(updatedAt);
    }


    // ==================================================
    // TEST 10. 존재하지 않는 도서
    // [수정] Disabled 제거 및 실제 예외 타입 검증
    // ==================================================

    @Test
    void 없는_도서를_수정하면_예외가_발생한다() {

        assertThatThrownBy(() ->
                bookService.updateBook(
                        999999L,
                        member.getId(),
                        statusOnly(ReadingStatus.READING)
                )
        ).isInstanceOf(BookNotFoundException.class);
    }


    // ==================================================
    // TEST 11. AI 표지 저장
    // ==================================================

    @Test
    void AI_표지를_저장하면_주소와_출처가_함께_바뀐다() {

        Book book = saveBook(
                ReadingStatus.UNREAD,
                ContentSource.USER
        );

        BookUpdateRequest req = new BookUpdateRequest(
                null, null, null, null,
                null, null,
                "data:image/png;base64,AAAA",
                CoverSource.AI
        );

        BookResponse res = bookService.updateBook(
                book.getId(),
                member.getId(),
                req
        );

        assertThat(res.coverImageUrl())
                .startsWith("data:image/png");

        assertThat(res.coverSource())
                .isEqualTo(CoverSource.AI);
    }
}