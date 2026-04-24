package com.example.membermanagement.adapter.in.web.common;

import java.time.OffsetDateTime;

/**
 * 예외 응답 형식을 한곳으로 모아 두면 컨트롤러마다 다른 구조를 반환하는 문제를 막을 수 있다.
 */
public record ApiErrorResponse(
        String code,
        String message,
        OffsetDateTime timestamp
) {

    public static ApiErrorResponse of(String code, String message) {
        return new ApiErrorResponse(code, message, OffsetDateTime.now());
    }
}
