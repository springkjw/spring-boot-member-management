package com.example.membermanagement.domain.auth;

import java.time.Instant;

/**
 * 로그인 또는 재발급 결과로 함께 움직이는 access/refresh 토큰 묶음이다.
 */
public record TokenPair(
        String accessToken,
        String refreshToken,
        Instant accessTokenExpiresAt,
        Instant refreshTokenExpiresAt
) {
}
