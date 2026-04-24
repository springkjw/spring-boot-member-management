package com.example.membermanagement.application.common;

/**
 * 웹 응답 포맷과 유스케이스 예외를 느슨하게 연결하기 위한 공통 에러 코드다.
 */
public enum ErrorCode {
    EMAIL_ALREADY_EXISTS,
    MEMBER_NOT_FOUND,
    INVALID_CREDENTIALS,
    PASSWORD_MISMATCH,
    INVALID_INPUT,
    MEMBER_ALREADY_DELETED,
    INVALID_REFRESH_TOKEN,
    REFRESH_TOKEN_REUSED,
    UNAUTHORIZED,
    FORBIDDEN
}
