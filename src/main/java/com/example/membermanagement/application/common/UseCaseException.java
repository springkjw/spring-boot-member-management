package com.example.membermanagement.application.common;

/**
 * 유스케이스 수준에서 의도적으로 거절한 상황을 표현한다.
 *
 * <p>나중에 웹 어댑터는 이 예외를 받아 공통 에러 응답으로 변환하면 된다.</p>
 */
public class UseCaseException extends RuntimeException {

    private final ErrorCode errorCode;

    public UseCaseException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }
}
