package com.example.membermanagement.adapter.in.web.auth.response;

import java.time.Instant;

public record RefreshTokenResponse(
        String accessToken,
        Instant accessTokenExpiresAt
) {
}
