package com.example.membermanagement.adapter.in.web.common;

import com.example.membermanagement.application.common.ErrorCode;
import com.example.membermanagement.application.common.UseCaseException;

import io.jsonwebtoken.JwtException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 유스케이스와 웹 계층 사이의 예외 번역 지점을 따로 두어,
 * 애플리케이션 코드가 HTTP 상태코드를 직접 알지 않게 한다.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UseCaseException.class)
    public ResponseEntity<ApiErrorResponse> handleUseCaseException(UseCaseException exception) {
        HttpStatus status = switch (exception.getErrorCode()) {
            case EMAIL_ALREADY_EXISTS -> HttpStatus.CONFLICT;
            case MEMBER_NOT_FOUND -> HttpStatus.NOT_FOUND;
            case INVALID_CREDENTIALS, INVALID_REFRESH_TOKEN, UNAUTHORIZED, PASSWORD_MISMATCH -> HttpStatus.UNAUTHORIZED;
            case FORBIDDEN -> HttpStatus.FORBIDDEN;
            case REFRESH_TOKEN_REUSED, MEMBER_ALREADY_DELETED -> HttpStatus.CONFLICT;
            case INVALID_INPUT -> HttpStatus.BAD_REQUEST;
        };

        return ResponseEntity.status(status)
                .body(ApiErrorResponse.of(exception.getErrorCode().name(), exception.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidationException(MethodArgumentNotValidException exception) {
        String message = exception.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(error -> error.getDefaultMessage() == null ? "요청 값이 올바르지 않습니다." : error.getDefaultMessage())
                .orElse("요청 값이 올바르지 않습니다.");

        return ResponseEntity.badRequest()
                .body(ApiErrorResponse.of(ErrorCode.INVALID_INPUT.name(), message));
    }

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public ResponseEntity<ApiErrorResponse> handleDomainException(RuntimeException exception) {
        return ResponseEntity.badRequest()
                .body(ApiErrorResponse.of(ErrorCode.INVALID_INPUT.name(), exception.getMessage()));
    }

    @ExceptionHandler(JwtException.class)
    public ResponseEntity<ApiErrorResponse> handleJwtException(JwtException exception) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiErrorResponse.of(ErrorCode.INVALID_REFRESH_TOKEN.name(), "토큰이 유효하지 않습니다."));
    }
}
