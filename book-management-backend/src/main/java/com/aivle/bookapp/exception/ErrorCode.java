package com.aivle.bookapp.exception;

import org.springframework.http.HttpStatus;

public enum ErrorCode {

    // ==================================================
    // 01. COMMON - 공통 요청 오류
    // ==================================================

    // 400 - 잘못된 요청
    INVALID_REQUEST(
            HttpStatus.BAD_REQUEST,
            "잘못된 요청입니다."
    ),

    // 400 - JSON 문법 오류 또는 Request Body 누락
    INVALID_REQUEST_BODY(
            HttpStatus.BAD_REQUEST,
            "요청 데이터 형식이 올바르지 않습니다."
    ),

    // 400 - 요청 파라미터 타입 불일치
    INVALID_PARAMETER_TYPE(
            HttpStatus.BAD_REQUEST,
            "요청 파라미터 타입이 올바르지 않습니다."
    ),

    // 400 - DTO 유효성 검증 실패
    VALIDATION_FAILED(
            HttpStatus.BAD_REQUEST,
            "입력값 검증에 실패했습니다."
    ),

    // 404 - 존재하지 않는 API
    API_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "요청하신 API를 찾을 수 없습니다."
    ),

    // 405 - 지원하지 않는 HTTP Method
    METHOD_NOT_ALLOWED(
            HttpStatus.METHOD_NOT_ALLOWED,
            "지원하지 않는 HTTP 요청 방식입니다."
    ),

    // 415 - 지원하지 않는 Content-Type
    UNSUPPORTED_MEDIA_TYPE(
            HttpStatus.UNSUPPORTED_MEDIA_TYPE,
            "지원하지 않는 데이터 형식입니다."
    ),


    // ==================================================
    // 02. GET - 도서 목록 및 상세 조회 오류
    // GET /api/books
    // GET /api/books/{id}
    // ==================================================

    // 400 - 유효하지 않은 도서 ID
    INVALID_BOOK_ID(
            HttpStatus.BAD_REQUEST,
            "올바르지 않은 도서 ID입니다."
    ),

    // 404 - 존재하지 않는 도서
    BOOK_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "존재하지 않는 도서입니다."
    ),

    // 500 - 도서 조회 실패
    BOOK_READ_FAILED(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "도서 조회 중 오류가 발생했습니다."
    ),


    // ==================================================
    // 03. POST - 도서 등록 오류
    // POST /api/books
    // 입력값 검증 오류는 PATCH에서도 재사용
    // ==================================================

    // 400 - 제목 누락, 공백 또는 50자 초과
    INVALID_BOOK_TITLE(
            HttpStatus.BAD_REQUEST,
            "도서 제목은 1~50자로 입력해야 합니다."
    ),

    // 400 - 저자 누락, 공백 또는 20자 초과
    INVALID_BOOK_AUTHOR(
            HttpStatus.BAD_REQUEST,
            "저자는 1~20자로 입력해야 합니다."
    ),

    // 400 - 도서 내용 누락, 공백 또는 2000자 초과
    INVALID_BOOK_CONTENT(
            HttpStatus.BAD_REQUEST,
            "도서 내용은 1~2000자로 입력해야 합니다."
    ),

    // 400 - 허용되지 않은 독서 상태
    // unread, reading, completed
    INVALID_READING_STATUS(
            HttpStatus.BAD_REQUEST,
            "올바르지 않은 독서 상태입니다."
    ),

    // 400 - 별점 범위 초과
    // null은 미평가 상태로 허용
    INVALID_RATING(
            HttpStatus.BAD_REQUEST,
            "별점은 1~5 사이의 정수여야 합니다."
    ),

    // 400 - 한 줄 평 길이 초과
    INVALID_ONE_LINE_REVIEW(
            HttpStatus.BAD_REQUEST,
            "한 줄 평은 100자 이하로 입력해야 합니다."
    ),

    // 400 - 허용되지 않은 표지 이미지 출처
    // none, external, ai
    INVALID_COVER_SOURCE(
            HttpStatus.BAD_REQUEST,
            "올바르지 않은 표지 출처입니다."
    ),

    // 400 - 허용되지 않은 도서 내용 출처
    // user, external
    INVALID_CONTENT_SOURCE(
            HttpStatus.BAD_REQUEST,
            "올바르지 않은 내용 출처입니다."
    ),

    // 400 - ISBN 길이 초과
    INVALID_ISBN(
            HttpStatus.BAD_REQUEST,
            "ISBN은 13자 이하로 입력해야 합니다."
    ),

    // 400 - 출처 URL 길이 초과
    INVALID_SOURCE_URL(
            HttpStatus.BAD_REQUEST,
            "출처 URL은 500자 이하로 입력해야 합니다."
    ),

    // 409 - 도서 중복 등록
    BOOK_DUPLICATE(
            HttpStatus.CONFLICT,
            "이미 등록된 도서입니다."
    ),

    // 500 - 도서 등록 실패
    BOOK_CREATE_FAILED(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "도서 등록 중 오류가 발생했습니다."
    ),


    // ==================================================
    // 04. PATCH - 도서 수정 오류
    // PATCH /api/books/{id}
    // ==================================================

    // 400 - 수정할 수 없는 필드
    INVALID_UPDATE_FIELD(
            HttpStatus.BAD_REQUEST,
            "수정할 수 없는 필드입니다."
    ),

    // 409 - 도서 수정 충돌
    BOOK_UPDATE_CONFLICT(
            HttpStatus.CONFLICT,
            "도서 수정 중 충돌이 발생했습니다."
    ),

    // 500 - 도서 수정 실패
    BOOK_UPDATE_FAILED(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "도서 수정 중 오류가 발생했습니다."
    ),


    // ==================================================
    // 05. DELETE - 도서 삭제 오류
    // DELETE /api/books/{id}
    // ==================================================

    // 409 - 외래키 제약조건 등으로 삭제 불가
    BOOK_DELETE_CONFLICT(
            HttpStatus.CONFLICT,
            "현재 도서를 삭제할 수 없습니다."
    ),

    // 500 - 도서 삭제 실패
    BOOK_DELETE_FAILED(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "도서 삭제 중 오류가 발생했습니다."
    ),


    // ==================================================
    // 06. SERVER / DATABASE - 서버 및 DB 오류
    // ==================================================

    // 500 - 데이터베이스 처리 오류
    DATABASE_ERROR(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "데이터베이스 처리 중 오류가 발생했습니다."
    ),

    // 500 - 서버 내부 오류
    INTERNAL_SERVER_ERROR(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "서버 내부 오류가 발생했습니다."
    ),

    // 503 - 서비스 이용 불가
    SERVICE_UNAVAILABLE(
            HttpStatus.SERVICE_UNAVAILABLE,
            "현재 서비스를 사용할 수 없습니다."
    ),


    // ==================================================
    // 07. EXTERNAL API - 외부 API 연동 오류
    // GET /api/book-search
    // POST /api/covers
    // ==================================================

    // 502 - 외부 API 호출 실패
    EXTERNAL_API_ERROR(
            HttpStatus.BAD_GATEWAY,
            "외부 도서 검색 서비스 호출에 실패했습니다."
    ),


    // ==================================================
    // 08. MEMBER / AUTH - 회원 및 인증 관련 오류
    // A-B 담당자 공통 ErrorCode
    // ==================================================

    // 401 Unauthorized
    // 로그인하지 않았거나 세션이 만료된 경우
    UNAUTHORIZED(
            HttpStatus.UNAUTHORIZED,
            "로그인이 필요합니다."
    ),

    // 403 Forbidden
    // 허용되지 않은 요청 출처
    INVALID_ORIGIN(
            HttpStatus.FORBIDDEN,
            "허용되지 않은 요청 출처입니다."
    ),

    // 409 Conflict
    // UNIQUE, FK 등 DB 제약조건 위반
    DATA_INTEGRITY_CONFLICT(
            HttpStatus.CONFLICT,
            "데이터 제약조건에 위배되는 요청입니다."
    ),

    // 400 Bad Request
    // 이메일 입력값 검증 실패
    INVALID_EMAIL(
            HttpStatus.BAD_REQUEST,
            "올바른 이메일을 입력해 주세요."
    ),

    // 400 Bad Request
    // 비밀번호 입력값 검증 실패
    INVALID_PASSWORD(
            HttpStatus.BAD_REQUEST,
            "올바른 비밀번호를 입력해 주세요."
    ),

    // 400 Bad Request
    // 닉네임 입력값 검증 실패
    INVALID_NICKNAME(
            HttpStatus.BAD_REQUEST,
            "닉네임은 1~20자로 입력해야 합니다."
    ),

    // 401 Unauthorized
    // 이메일 또는 비밀번호 불일치
    LOGIN_FAILED(
            HttpStatus.UNAUTHORIZED,
            "이메일 또는 비밀번호가 올바르지 않습니다."
    ),

    // 409 Conflict
    // 이미 가입된 이메일
    DUPLICATE_EMAIL(
            HttpStatus.CONFLICT,
            "이미 사용 중인 이메일입니다."
    ),

    // 403 Forbidden
    // 타인의 회원정보 또는 도서에 대한 권한 없는 접근
    FORBIDDEN(
            HttpStatus.FORBIDDEN,
            "접근 권한이 없습니다."
    ),

    // 404 Not Found
    // 존재하지 않는 회원
    MEMBER_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "존재하지 않는 회원입니다."
    );


    // ==================================================
    // 09. 필드 및 생성자
    // ==================================================

    // HTTP 응답 상태 코드
    private final HttpStatus status;

    // 클라이언트에게 전달할 오류 메시지
    private final String message;

    // ErrorCode Enum 생성자
    ErrorCode(HttpStatus status, String message) {
        this.status = status;
        this.message = message;
    }

    // HTTP 상태 객체 반환
    public HttpStatus getStatus() {
        return status;
    }

    // HTTP 상태 숫자 반환
    public int getStatusCode() {
        return status.value();
    }

    // 오류 메시지 반환
    public String getMessage() {
        return message;
    }
}