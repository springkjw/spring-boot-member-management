package com.example.membermanagement.adapter.in.web.auth.response;

import java.time.Instant;

public record LoginResponse(
        String accessToken,
        Instant accessTokenExpiresAt,
        Long memberId,
        String email,
        String name,
        String role,
        String status
) {
}
