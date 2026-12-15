package com.aivle.bookapp.config;

import com.aivle.bookapp.exception.BusinessException;
import com.aivle.bookapp.exception.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpMethod;
import org.springframework.web.servlet.HandlerInterceptor;

public class LoginInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler
    ) {
        String method = request.getMethod();
        String path = request.getRequestURI();

        // 1. CORS 사전 요청 허용
        if (HttpMethod.OPTIONS.matches(method)) {
            return true;
        }

        // 2. 도서 조회는 로그인 없이 허용
        if ((HttpMethod.GET.matches(method)
                || HttpMethod.HEAD.matches(method))
                && (path.equals("/api/books")
                || path.startsWith("/api/books/"))) {
            return true;
        }

        // 3. 기존 세션 가져오기
        HttpSession session = request.getSession(false);

        // 4. 로그인하지 않은 회원 접근 차단
        if (session == null
                || !(session.getAttribute(SessionKeys.MEMBER_ID)
                instanceof Long)) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }

        // 5. 로그인한 회원은 접근 허용
        return true;
    }
}