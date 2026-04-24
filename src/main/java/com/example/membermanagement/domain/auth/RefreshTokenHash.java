package com.example.membermanagement.domain.auth;

/**
 * 리프레시 토큰 원문을 그대로 저장하지 않기 위한 값 객체다.
 */
public record RefreshTokenHash(String value) {

    public RefreshTokenHash {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("리프레시 토큰 해시는 비어 있을 수 없습니다.");
        }
    }
}
