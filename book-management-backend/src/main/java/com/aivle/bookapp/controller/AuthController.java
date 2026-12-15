package com.aivle.bookapp.controller;

import com.aivle.bookapp.config.SessionKeys;
import com.aivle.bookapp.dto.MemberCreateRequest;
import com.aivle.bookapp.dto.MemberLoginRequest;
import com.aivle.bookapp.dto.MemberUpdateRequest;
import com.aivle.bookapp.dto.MemberResponse;
import com.aivle.bookapp.exception.BusinessException;
import com.aivle.bookapp.exception.ErrorCode;
import com.aivle.bookapp.service.AuthService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/members")
public class AuthController {

    private final AuthService authService;

    // ==========================================
    // A-01. 회원가입
    // ==========================================
    @PostMapping
    public ResponseEntity<MemberResponse> createMember(
            @Valid @RequestBody MemberCreateRequest request
    ) {
        MemberResponse response =
                authService.createMember(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // ==========================================
    // A-02. 로그인
    // ==========================================
    @PostMapping("/login")
    public ResponseEntity<MemberResponse> loginMember(
            @Valid @RequestBody MemberLoginRequest request,
            HttpServletRequest httpRequest
    ) {
        MemberResponse member =
                authService.loginMember(request);

        // 세션 생성
        HttpSession session =
                httpRequest.getSession(true);

        // 세션 고정 공격 방지
        httpRequest.changeSessionId();

        // 로그인 회원 ID 저장
        session.setAttribute(
                SessionKeys.MEMBER_ID,
                member.id()
        );

        return ResponseEntity.ok(member);
    }

    // ==========================================
    // A-03. 로그아웃
    // ==========================================
    @PostMapping("/logout")
    public ResponseEntity<Void> logoutMember(
            HttpServletRequest httpRequest
    ) {
        HttpSession session =
                httpRequest.getSession(false);

        if (session != null) {
            session.invalidate();
        }

        return ResponseEntity.noContent().build();
    }

    // ==========================================
    // A-04. 회원정보 조회
    // ==========================================
    @GetMapping("/{id}")
    public ResponseEntity<MemberResponse> getMember(
            @PathVariable("id") Long id,
            HttpServletRequest httpRequest
    ) {
        validateMemberAccess(id, httpRequest);

        return ResponseEntity.ok(
                authService.getMember(id)
        );
    }

    // ==========================================
    // A-05. 회원정보 수정
    // ==========================================
    @PatchMapping("/{id}")
    public ResponseEntity<MemberResponse> updateMember(
            @PathVariable("id") Long id,
            @Valid @RequestBody MemberUpdateRequest request,
            HttpServletRequest httpRequest
    ) {
        validateMemberAccess(id, httpRequest);

        return ResponseEntity.ok(
                authService.updateMember(id, request)
        );
    }

    // ==========================================
    // 공통 메서드 - 로그인 및 접근 권한 검증
    // ==========================================
    private void validateMemberAccess(
            Long memberId,
            HttpServletRequest httpRequest
    ) {
        HttpSession session =
                httpRequest.getSession(false);

        // 세션 존재 여부 확인
        if (session == null) {
            throw new BusinessException(
                    ErrorCode.UNAUTHORIZED
            );
        }

        Object sessionMemberId =
                session.getAttribute(SessionKeys.MEMBER_ID);

        // 로그인 여부 확인
        if (!(sessionMemberId instanceof Long)) {
            throw new BusinessException(
                    ErrorCode.UNAUTHORIZED
            );
        }

        // 본인 정보 접근 여부 확인
        if (!memberId.equals(sessionMemberId)) {
            throw new BusinessException(
                    ErrorCode.FORBIDDEN
            );
        }
    }
}