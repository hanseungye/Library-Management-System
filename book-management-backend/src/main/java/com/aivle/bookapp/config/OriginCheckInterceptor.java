package com.aivle.bookapp.config;

import com.aivle.bookapp.exception.BusinessException;
import com.aivle.bookapp.exception.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

public class OriginCheckInterceptor implements HandlerInterceptor {

    // 허용된 요청 출처
    private static final String FRONTEND_ORIGIN =
            "http://localhost:5173";

    private static final String BACKEND_ORIGIN =
            "http://localhost:8080";

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler
    ) {
        String method = request.getMethod();

        // 1. 조회 및 CORS 사전 요청은 통과
        if ("GET".equals(method)
                || "HEAD".equals(method)
                || "OPTIONS".equals(method)) {
            return true;
        }

        // 2. 요청 출처 확인
        String origin = request.getHeader("Origin");

        // 3. 허용되지 않은 출처의 요청 차단
        if (!FRONTEND_ORIGIN.equals(origin)
               && !BACKEND_ORIGIN.equals(origin)) {
            throw new BusinessException(ErrorCode.INVALID_ORIGIN);
        }

        // 4. 정상 요청 허용
        return true;
    }
}