package com.aivle.bookapp;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:bookapp-context-test",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "kakao.rest-key="
})
class BookappApplicationTests {

    @Test
    void contextLoads() {
        // Spring Boot ApplicationContext 정상 실행 검증
    }
}