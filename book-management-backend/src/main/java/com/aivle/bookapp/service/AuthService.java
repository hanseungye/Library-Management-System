package com.aivle.bookapp.service;

import com.aivle.bookapp.dto.MemberCreateRequest;
import com.aivle.bookapp.dto.MemberLoginRequest;
import com.aivle.bookapp.dto.MemberResponse;
import com.aivle.bookapp.dto.MemberUpdateRequest;

import com.aivle.bookapp.entity.Member;
import com.aivle.bookapp.repository.MemberRepository;

import com.aivle.bookapp.exception.BusinessException;
import com.aivle.bookapp.exception.ErrorCode;

import lombok.RequiredArgsConstructor;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthService {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    // ==========================================
    // A-01. 회원가입
    // ==========================================
    @Transactional
    public MemberResponse createMember(
            MemberCreateRequest request
    ) {
        String email = normalizeEmail(request.email());

        // 이메일 중복 확인
        if (memberRepository.existsByEmail(email)) {
            throw new BusinessException(
                    ErrorCode.DUPLICATE_EMAIL
            );
        }

        // BCrypt 비밀번호 길이 검증
        validatePassword(request.password());

        // 비밀번호 해싱
        String encodedPassword =
                passwordEncoder.encode(request.password());

        // 회원 Entity 생성
        Member member = new Member(
                email,
                encodedPassword,
                request.nickname()
        );

        // DB 저장
        Member savedMember = memberRepository.save(member);

        return MemberResponse.from(savedMember);
    }

    // ==========================================
    // A-02. 로그인
    // ==========================================
    public MemberResponse loginMember(
            MemberLoginRequest request
    ) {
        String email = normalizeEmail(request.email());

        // BCrypt 입력 길이 초과 방지
        if (request.password()
                .getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BusinessException(ErrorCode.LOGIN_FAILED);
        }

        // 이메일로 회원 조회
        Member member = memberRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.LOGIN_FAILED
                ));

        // 비밀번호 검증
        if (!passwordEncoder.matches(
                request.password(),
                member.getPassword()
        )) {
            throw new BusinessException(
                    ErrorCode.LOGIN_FAILED
            );
        }

        return MemberResponse.from(member);
    }

    // ==========================================
    // A-04. 회원정보 조회
    // ==========================================
    public MemberResponse getMember(Long memberId) {

        Member member = findMemberById(memberId);

        return MemberResponse.from(member);
    }

    // ==========================================
    // A-05. 회원정보 수정
    // ==========================================
    @Transactional
    public MemberResponse updateMember(
            Long memberId,
            MemberUpdateRequest request
    ) {
        Member member = findMemberById(memberId);

        // 닉네임 변경
        member.changeNickname(request.nickname());

        // 변경 감지 및 updatedAt 반영
        memberRepository.flush();

        return MemberResponse.from(member);
    }

    // ==========================================
    // 공통 메서드
    // ==========================================

    // 회원 ID로 조회
    private Member findMemberById(Long memberId) {

        return memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.MEMBER_NOT_FOUND
                ));
    }

    // 이메일 정규화
    private String normalizeEmail(String email) {

        return email.trim().toLowerCase(Locale.ROOT);
    }

    // BCrypt 비밀번호 검증
    private void validatePassword(String password) {

        if (password == null
                || password.length() < 8
                || password.getBytes(
                        StandardCharsets.UTF_8
                ).length > 72) {

            throw new BusinessException(
                    ErrorCode.INVALID_PASSWORD
            );
        }
    }
}