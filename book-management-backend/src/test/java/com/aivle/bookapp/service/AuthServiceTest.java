package com.aivle.bookapp.service;

import com.aivle.bookapp.dto.MemberCreateRequest;
import com.aivle.bookapp.dto.MemberLoginRequest;
import com.aivle.bookapp.dto.MemberUpdateRequest;
import com.aivle.bookapp.dto.MemberResponse;

import com.aivle.bookapp.entity.Member;
import com.aivle.bookapp.repository.MemberRepository;

import com.aivle.bookapp.exception.BusinessException;
import com.aivle.bookapp.exception.ErrorCode;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:auth-test",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "kakao.rest-key="
})
@Transactional
class AuthServiceTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private static final String EMAIL = "test@example.com";
    private static final String PASSWORD = "test1234";
    private static final String NICKNAME = "테스트회원";

    // 공통 테스트 회원 생성
    private MemberResponse createTestMember() {
        return authService.createMember(
                new MemberCreateRequest(
                        EMAIL,
                        PASSWORD,
                        NICKNAME
                )
        );
    }

    // ==========================================
    // TEST 01. 정상 회원가입
    // ==========================================
    @Test
    @DisplayName("정상 회원가입 시 회원이 DB에 저장된다")
    void createMemberSuccess() {

        MemberResponse response = createTestMember();

        assertThat(response.id()).isNotNull();
        assertThat(response.email()).isEqualTo(EMAIL);
        assertThat(response.nickname()).isEqualTo(NICKNAME);

        assertThat(memberRepository.findById(response.id()))
                .isPresent();
    }

    // ==========================================
    // TEST 02. BCrypt 비밀번호 해싱
    // ==========================================
    @Test
    @DisplayName("비밀번호가 BCrypt로 해싱되어 저장된다")
    void passwordEncodingSuccess() {

        MemberResponse response = createTestMember();

        Member member = memberRepository
                .findById(response.id())
                .orElseThrow();

        // 평문 비밀번호 저장 방지
        assertThat(member.getPassword())
                .isNotEqualTo(PASSWORD);

        // BCrypt 해시 형식 확인
        assertThat(member.getPassword())
                .startsWith("$2a$12$");

        // 원본 비밀번호와 해시 일치 여부
        assertThat(passwordEncoder.matches(
                PASSWORD,
                member.getPassword()
        )).isTrue();
    }

    // ==========================================
    // TEST 03. 이메일 중복 가입
    // ==========================================
    @Test
    @DisplayName("동일한 이메일로 가입하면 예외가 발생한다")
    void duplicateEmailFailure() {

        createTestMember();

        assertThatThrownBy(this::createTestMember)
                .isInstanceOfSatisfying(
                        BusinessException.class,
                        exception -> assertThat(
                                exception.getErrorCode()
                        ).isEqualTo(ErrorCode.DUPLICATE_EMAIL)
                );
    }

    // ==========================================
    // TEST 04. 정상 로그인
    // ==========================================
    @Test
    @DisplayName("올바른 이메일과 비밀번호로 로그인한다")
    void loginSuccess() {

        MemberResponse created = createTestMember();

        MemberResponse response = authService.loginMember(
                new MemberLoginRequest(
                        EMAIL,
                        PASSWORD
                )
        );

        assertThat(response.id())
                .isEqualTo(created.id());

        assertThat(response.email())
                .isEqualTo(EMAIL);
    }

    // ==========================================
    // TEST 05. 잘못된 비밀번호
    // ==========================================
    @Test
    @DisplayName("비밀번호가 일치하지 않으면 로그인에 실패한다")
    void invalidPasswordFailure() {

        createTestMember();

        assertThatThrownBy(() ->
                authService.loginMember(
                        new MemberLoginRequest(
                                EMAIL,
                                "wrong-password"
                        )
                )
        ).isInstanceOfSatisfying(
                BusinessException.class,
                exception -> assertThat(
                        exception.getErrorCode()
                ).isEqualTo(ErrorCode.LOGIN_FAILED)
        );
    }

    // ==========================================
    // TEST 06. 존재하지 않는 이메일
    // ==========================================
    @Test
    @DisplayName("존재하지 않는 회원은 로그인할 수 없다")
    void memberNotFoundFailure() {

        assertThatThrownBy(() ->
                authService.loginMember(
                        new MemberLoginRequest(
                                "unknown@example.com",
                                PASSWORD
                        )
                )
        ).isInstanceOfSatisfying(
                BusinessException.class,
                exception -> assertThat(
                        exception.getErrorCode()
                ).isEqualTo(ErrorCode.LOGIN_FAILED)
        );
    }

    // ==========================================
    // TEST 07. 회원정보 조회
    // ==========================================
    @Test
    @DisplayName("회원 ID로 회원정보를 조회한다")
    void getMemberSuccess() {

        MemberResponse created = createTestMember();

        MemberResponse response =
                authService.getMember(created.id());

        assertThat(response.id())
                .isEqualTo(created.id());

        assertThat(response.email())
                .isEqualTo(EMAIL);

        assertThat(response.nickname())
                .isEqualTo(NICKNAME);
    }

    // ==========================================
    // TEST 08. 회원정보 수정
    // ==========================================
    @Test
    @DisplayName("회원의 닉네임을 변경한다")
    void updateMemberSuccess() {

        MemberResponse created = createTestMember();

        MemberResponse updated =
                authService.updateMember(
                        created.id(),
                        new MemberUpdateRequest("수정된회원")
                );

        assertThat(updated.nickname())
                .isEqualTo("수정된회원");

        assertThat(updated.email())
                .isEqualTo(EMAIL);

        assertThat(updated.id())
                .isEqualTo(created.id());
    }

    // ==========================================
    // TEST 09. 존재하지 않는 회원 조회
    // ==========================================
    @Test
    @DisplayName("존재하지 않는 회원을 조회하면 예외가 발생한다")
    void getMemberFailure() {

        assertThatThrownBy(() ->
                authService.getMember(999999L)
        ).isInstanceOfSatisfying(
                BusinessException.class,
                exception -> assertThat(
                        exception.getErrorCode()
                ).isEqualTo(ErrorCode.MEMBER_NOT_FOUND)
        );
    }

    // ==========================================
    // TEST 10. 비밀번호 최소 길이 검증
    // ==========================================
    @Test
    @DisplayName("8자 미만의 비밀번호는 회원가입할 수 없다")
    void shortPasswordFailure() {

        assertThatThrownBy(() ->
                authService.createMember(
                        new MemberCreateRequest(
                                EMAIL,
                                "1234",
                                NICKNAME
                        )
                )
        ).isInstanceOfSatisfying(
                BusinessException.class,
                exception -> assertThat(
                        exception.getErrorCode()
                ).isEqualTo(ErrorCode.INVALID_PASSWORD)
        );
    }
}