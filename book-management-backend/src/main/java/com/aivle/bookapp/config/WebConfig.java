package com.aivle.bookapp.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    // CORS 설정
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("http://localhost:5173")
                .allowedMethods("GET", "POST", "PUT",
                        "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

    // 인터셉터 등록
    @Override
    public void addInterceptors(InterceptorRegistry registry) {

        // 1. 요청 출처 검사
        registry.addInterceptor(new OriginCheckInterceptor())
                .addPathPatterns("/api/**")
                .order(1);

        // 2. 로그인 여부 검사
        registry.addInterceptor(new LoginInterceptor())
                .addPathPatterns(
                        "/api/books",
                        "/api/books/**",
                        "/api/members/{id}",
                        "/api/covers"
                )
                .excludePathPatterns(
                        "/api/members/login",
                        "/api/members/logout"
                )
                .order(2);
    }
}