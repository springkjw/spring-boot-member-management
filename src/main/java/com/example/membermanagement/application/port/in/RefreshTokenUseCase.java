package com.example.membermanagement.application.port.in;

import java.time.Instant;

public interface RefreshTokenUseCase {

    Result refresh(Command command);

    record Command(String refreshToken) {
    }

    record Result(
            String accessToken,
            Instant accessTokenExpiresAt,
            String refreshToken,
            Instant refreshTokenExpiresAt
    ) {
    }
}
