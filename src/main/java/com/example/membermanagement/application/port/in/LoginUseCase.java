package com.example.membermanagement.application.port.in;

import java.time.Instant;

public interface LoginUseCase {

    Result login(Command command);

    record Command(
            String email,
            String rawPassword
    ) {
    }

    /**
     * refresh token은 JSON 본문이 아니라 HttpOnly 쿠키에 담길 예정이므로,
     * 컨트롤러가 쿠키를 쓸 수 있을 만큼의 정보만 내부 계약에 포함한다.
     */
    record Result(
            String accessToken,
            Instant accessTokenExpiresAt,
            String refreshToken,
            Instant refreshTokenExpiresAt,
            Long memberId,
            String email,
            String name,
            String role,
            String status
    ) {
    }
}
