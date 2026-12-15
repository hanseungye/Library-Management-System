package com.aivle.bookapp.controller;

import com.aivle.bookapp.config.SessionKeys;

import com.aivle.bookapp.entity.Book;
import com.aivle.bookapp.entity.Member;

import com.aivle.bookapp.repository.BookRepository;
import com.aivle.bookapp.repository.MemberRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;

import static org.assertj.core.api.Assertions.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:book-controller-test",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "kakao.rest-key="
})
@AutoConfigureMockMvc
@Transactional
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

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

    private static final String ORIGIN =
            "http://localhost:5173";

    private static final String PASSWORD =
            "test1234";


    // ==================================================
    // 공통 테스트 회원 생성
    // ==================================================

    @BeforeEach
    void setUp() {

        String encodedPassword =
                passwordEncoder.encode(PASSWORD);

        memberA = memberRepository.saveAndFlush(
                new Member(
                        "controller-a@example.com",
                        encodedPassword,
                        "회원A"
                )
        );

        memberB = memberRepository.saveAndFlush(
                new Member(
                        "controller-b@example.com",
                        encodedPassword,
                        "회원B"
                )
        );
    }


    // ==================================================
    // 공통 로그인 요청 및 실제 세션 생성
    // ==================================================

    private MockHttpSession login(Member member)
            throws Exception {

        String request = """
                {
                    "email": "%s",
                    "password": "%s"
                }
                """.formatted(
                        member.getEmail(),
                        PASSWORD
                );

        MvcResult result = mockMvc.perform(
                        post("/api/members/login")
                                .header("Origin", ORIGIN)
                                .contentType(
                                        MediaType.APPLICATION_JSON
                                )
                                .content(request)
                )
                .andExpect(status().isOk())
                .andReturn();

        MockHttpSession session =
                (MockHttpSession) result
                        .getRequest()
                        .getSession(false);

        assertThat(session).isNotNull();

        assertThat(
                session.getAttribute(
                        SessionKeys.MEMBER_ID
                )
        ).isEqualTo(member.getId());

        return session;
    }


    // ==================================================
    // 공통 도서 데이터 생성
    // ==================================================

    private Book saveBook(Member member, String title) {

        Book book = new Book();

        book.setMember(member);
        book.setTitle(title);
        book.setAuthor("테스트저자");
        book.setContent("테스트 도서 내용");

        return bookRepository.saveAndFlush(book);
    }


    // ==================================================
    // 공통 도서 등록 JSON
    // ==================================================

    private String createRequest() {

        return """
                {
                    "title": "등록 테스트 도서",
                    "author": "테스트저자",
                    "content": "도서 등록 테스트입니다."
                }
                """;
    }


    // ==================================================
    // 공통 도서 수정 JSON
    // ==================================================

    private String updateRequest() {

        return """
                {
                    "title": "수정된 테스트 도서",
                    "rating": 5
                }
                """;
    }


    // ==================================================
    // TEST 01. 비로그인 도서 목록 조회
    // ==================================================

    @Test
    @DisplayName("비로그인 사용자도 전체 도서를 조회할 수 있다")
    void getBooksSuccess() throws Exception {

        saveBook(memberA, "회원 A의 도서");

        mockMvc.perform(
                        get("/api/books")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(
                        jsonPath("$[0].title")
                                .value("회원 A의 도서")
                );
    }


    // ==================================================
    // TEST 02. 비로그인 도서 상세 조회
    // ==================================================

    @Test
    @DisplayName("비로그인 사용자도 도서 상세정보를 조회할 수 있다")
    void getBookSuccess() throws Exception {

        Book book = saveBook(
                memberA,
                "상세 조회 도서"
        );

        mockMvc.perform(
                        get("/api/books/{id}", book.getId())
                )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.title")
                                .value("상세 조회 도서")
                );
    }


    // ==================================================
    // TEST 03. 비로그인 도서 등록 차단
    // ==================================================

    @Test
    @DisplayName("로그인하지 않으면 도서를 등록할 수 없다")
    void createBookUnauthorized() throws Exception {

        mockMvc.perform(
                        post("/api/books")
                                .header("Origin", ORIGIN)
                                .contentType(
                                        MediaType.APPLICATION_JSON
                                )
                                .content(createRequest())
                )
                .andExpect(status().isUnauthorized())
                .andExpect(
                        jsonPath("$.code")
                                .value("UNAUTHORIZED")
                );
    }


    // ==================================================
    // TEST 04. 로그인 후 도서 등록
    // ==================================================

    @Test
    @DisplayName("로그인 후 등록하면 세션 회원이 소유자로 저장된다")
    void createBookSuccess() throws Exception {

        MockHttpSession session = login(memberA);

        mockMvc.perform(
                        post("/api/books")
                                .session(session)
                                .header("Origin", ORIGIN)
                                .contentType(
                                        MediaType.APPLICATION_JSON
                                )
                                .content(createRequest())
                )
                .andExpect(status().isCreated())
                .andExpect(
                        jsonPath("$.title")
                                .value("등록 테스트 도서")
                );

        entityManager.flush();
        entityManager.clear();

        assertThat(
                bookRepository
                        .findAllByMember_IdOrderByCreatedAtDesc(
                                memberA.getId()
                        )
        )
                .hasSize(1)
                .allSatisfy(book ->
                        assertThat(book.getMember().getId())
                                .isEqualTo(memberA.getId())
                );
    }


    // ==================================================
    // TEST 05. 내 도서 목록 조회
    // ==================================================

    @Test
    @DisplayName("내 도서 목록에는 다른 회원의 도서가 포함되지 않는다")
    void getMyBooksSuccess() throws Exception {

        saveBook(memberA, "회원 A의 도서");
        saveBook(memberB, "회원 B의 도서");

        MockHttpSession session = login(memberA);

        mockMvc.perform(
                        get("/api/books/my")
                                .session(session)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(
                        jsonPath("$[0].title")
                                .value("회원 A의 도서")
                );
    }


    // ==================================================
    // TEST 06. 비로그인 내 도서 조회 차단
    // ==================================================

    @Test
    @DisplayName("로그인하지 않으면 내 도서 목록을 조회할 수 없다")
    void getMyBooksUnauthorized() throws Exception {

        mockMvc.perform(
                        get("/api/books/my")
                )
                .andExpect(status().isUnauthorized())
                .andExpect(
                        jsonPath("$.code")
                                .value("UNAUTHORIZED")
                );
    }


    // ==================================================
    // TEST 07. 본인 도서 수정
    // ==================================================

    @Test
    @DisplayName("회원은 자신의 도서를 수정할 수 있다")
    void updateOwnedBookSuccess() throws Exception {

        Book book = saveBook(
                memberA,
                "수정 전 도서"
        );

        MockHttpSession session = login(memberA);

        mockMvc.perform(
                        patch("/api/books/{id}", book.getId())
                                .session(session)
                                .header("Origin", ORIGIN)
                                .contentType(
                                        MediaType.APPLICATION_JSON
                                )
                                .content(updateRequest())
                )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.title")
                                .value("수정된 테스트 도서")
                )
                .andExpect(
                        jsonPath("$.rating").value(5)
                );
    }


    // ==================================================
    // TEST 08. 다른 회원 도서 수정 차단
    // ==================================================

    @Test
    @DisplayName("다른 회원의 도서를 수정하면 403을 반환한다")
    void updateOtherBookForbidden() throws Exception {

        Book book = saveBook(
                memberA,
                "회원 A의 도서"
        );

        MockHttpSession session = login(memberB);

        mockMvc.perform(
                        patch("/api/books/{id}", book.getId())
                                .session(session)
                                .header("Origin", ORIGIN)
                                .contentType(
                                        MediaType.APPLICATION_JSON
                                )
                                .content(updateRequest())
                )
                .andExpect(status().isForbidden())
                .andExpect(
                        jsonPath("$.code")
                                .value("FORBIDDEN")
                );

        entityManager.clear();

        Book found = bookRepository
                .findById(book.getId())
                .orElseThrow();

        assertThat(found.getTitle())
                .isEqualTo("회원 A의 도서");
    }


    // ==================================================
    // TEST 09. 본인 도서 삭제
    // ==================================================

    @Test
    @DisplayName("회원은 자신의 도서를 삭제할 수 있다")
    void deleteOwnedBookSuccess() throws Exception {

        Book book = saveBook(
                memberA,
                "삭제 테스트 도서"
        );

        MockHttpSession session = login(memberA);

        mockMvc.perform(
                        delete(
                                "/api/books/{id}",
                                book.getId()
                        )
                                .session(session)
                                .header("Origin", ORIGIN)
                )
                .andExpect(status().isNoContent());

        bookRepository.flush();
        entityManager.clear();

        assertThat(
                bookRepository.existsById(book.getId())
        ).isFalse();

        assertThat(
                memberRepository.existsById(memberA.getId())
        ).isTrue();
    }


    // ==================================================
    // TEST 10. 다른 회원 도서 삭제 차단
    // ==================================================

    @Test
    @DisplayName("다른 회원의 도서를 삭제하면 403을 반환한다")
    void deleteOtherBookForbidden() throws Exception {

        Book book = saveBook(
                memberA,
                "회원 A의 도서"
        );

        MockHttpSession session = login(memberB);

        mockMvc.perform(
                        delete(
                                "/api/books/{id}",
                                book.getId()
                        )
                                .session(session)
                                .header("Origin", ORIGIN)
                )
                .andExpect(status().isForbidden())
                .andExpect(
                        jsonPath("$.code")
                                .value("FORBIDDEN")
                );

        assertThat(
                bookRepository.existsById(book.getId())
        ).isTrue();
    }


    // ==================================================
    // TEST 11. 존재하지 않는 도서 조회
    // ==================================================

    @Test
    @DisplayName("존재하지 않는 도서를 조회하면 404를 반환한다")
    void getBookNotFound() throws Exception {

        mockMvc.perform(
                        get(
                                "/api/books/{id}",
                                Long.MAX_VALUE
                        )
                )
                .andExpect(status().isNotFound())
                .andExpect(
                        jsonPath("$.code")
                                .value("BOOK_NOT_FOUND")
                );
    }


    // ==================================================
    // TEST 12. 허용되지 않은 요청 출처 차단
    // ==================================================

    @Test
    @DisplayName("허용되지 않은 요청 출처의 도서 등록을 차단한다")
    void invalidOriginForbidden() throws Exception {

        MockHttpSession session = login(memberA);

        mockMvc.perform(
                        post("/api/books")
                                .session(session)
                                .header(
                                        "Origin",
                                        "https://invalid.example.com"
                                )
                                .contentType(
                                        MediaType.APPLICATION_JSON
                                )
                                .content(createRequest())
                )
                .andExpect(status().isForbidden());
    }


    // ==================================================
    // TEST 13. 로그아웃 및 세션 만료 검증
    // ==================================================

    @Test
    @DisplayName("로그아웃 후 보호된 도서 API에 접근할 수 없다")
    void logoutSessionSuccess() throws Exception {

        MockHttpSession session = login(memberA);

        mockMvc.perform(
                        post("/api/members/logout")
                                .session(session)
                                .header("Origin", ORIGIN)
                )
                .andExpect(status().isNoContent());

        assertThat(session.isInvalid()).isTrue();

        mockMvc.perform(
                        post("/api/books")
                                .header("Origin", ORIGIN)
                                .contentType(
                                        MediaType.APPLICATION_JSON
                                )
                                .content(createRequest())
                )
                .andExpect(status().isUnauthorized());
    }


    // ==================================================
    // TEST 14. 잘못된 도서 데이터 등록 차단
    // ==================================================

    @Test
    @DisplayName("필수값이 없는 도서를 등록하면 400을 반환한다")
    void invalidBookRequest() throws Exception {

        MockHttpSession session = login(memberA);

        mockMvc.perform(
                        post("/api/books")
                                .session(session)
                                .header("Origin", ORIGIN)
                                .contentType(
                                        MediaType.APPLICATION_JSON
                                )
                                .content("{}")
                )
                .andExpect(status().isBadRequest());
    }
}