package com.example.membermanagement.domain.auth;

/**
 * 인증 세션 식별자를 값 객체로 감싸서, 회원 식별자와 섞이지 않게 한다.
 */
public record AuthSessionId(Long value) {

    public AuthSessionId {
        if (value == null) {
            throw new IllegalArgumentException("인증 세션 식별자는 null일 수 없습니다.");
        }

        if (value <= 0) {
            throw new IllegalArgumentException("인증 세션 식별자는 1 이상이어야 합니다.");
        }
    }
}
