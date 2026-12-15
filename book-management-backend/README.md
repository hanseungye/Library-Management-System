# book-management-backend

AI 표지 생성 도서관리 시스템의 백엔드입니다.
기존 프론트엔드가 쓰던 json-server(db.json)를 Spring Boot + H2로 대체합니다.

- 프론트엔드 레포: https://github.com/aivle-book-system-team/book-management-frontend

## 기술 스택

| 구분 | 내용                                                        |
|---|-------------------------------------------------------------|
| Language | Java 17                                                     |
| Framework | Spring Boot 4.1.3 (Spring Web, Spring Data JPA, Validation) |
| DB | H2 (파일 모드, `./data/bookdb`)                             |
| API 문서 | springdoc-openapi (Swagger UI)                              |
| Build | Gradle                                                      |

## 실행 방법

### 1. 사전 준비
- JDK 17 설치 (`java -version`으로 확인)

### 2. 서버 실행 (Command Prompt)
```bat
gradlew.bat bootRun
```
`Started BookappApplication` 로그가 보이면 성공입니다. 기본 포트는 **8080**입니다.

### 3. 프론트엔드와 함께 실행
1. 백엔드 실행 (8080)
2. 프론트엔드 실행 (`npm run dev`, 5173)
3. 프론트 `.env`의 `VITE_API_BASE`를 `http://localhost:8080`으로 설정

## 주요 주소

| 용도 | 주소 |
|---|---|
| Swagger UI (API 명세) | http://localhost:8080/swagger-ui.html |
| H2 콘솔 | http://localhost:8080/h2-console |

### H2 콘솔 접속 정보
| 항목 | 값 |
|---|---|
| JDBC URL | `jdbc:h2:file:./data/bookdb` |
| User Name | `sa` |
| Password | (비워 둠) |

> DB 파일은 `data/` 폴더에 생성되며 Git에 올라가지 않습니다.
> 데이터를 초기화하려면 서버를 끄고 `data/` 폴더를 삭제한 뒤 다시 실행하세요.

## 프로젝트 구조

```
src/main/java/com/aivle/bookapp
├─ BookappApplication.java
├─ config/        # WebConfig(CORS) 등 설정
├─ controller/    # 요청/응답 처리
├─ service/       # 비즈니스 규칙 (날짜 계산 등)
├─ repository/    # DB 접근 (JPA)
├─ entity/        # JPA 엔티티, enum
├─ dto/           # 요청/응답 객체
├─ client/        # 외부 API 호출 (카카오 도서 검색)
└─ exception/     # 공통 에러 처리
```

## CORS

`config/WebConfig.java`에서 `http://localhost:5173`의 `/api/**` 요청만 허용합니다.
(GET, POST, PATCH, DELETE, OPTIONS)

## 협업 규칙

- `main`에 직접 push 금지 → 브랜치에서 작업 후 PR로 머지
- `git push --force` 금지
- 브랜치명: `feat/기능명`, `fix/버그명`, `chore/설정명`
    - 예: `feat/book-entity`, `feat/book-api`, `feat/book-search`, `chore/error-handler`
- 커밋 메시지: `feat:`, `fix:`, `chore:`, `docs:` 접두어 사용
- `build.gradle`, `application.yaml`처럼 공용 파일을 수정할 때는 먼저 공유하기
- API 키는 절대 커밋하지 않기 (환경변수로만 주입)