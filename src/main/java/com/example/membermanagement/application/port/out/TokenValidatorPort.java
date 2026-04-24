package com.example.membermanagement.application.port.out;

import com.example.membermanagement.domain.auth.AuthSessionId;
import com.example.membermanagement.domain.member.MemberId;

public interface TokenValidatorPort {

    AccessTokenClaims validateAccessToken(String accessToken);

    RefreshTokenClaims validateRefreshToken(String refreshToken);

    record AccessTokenClaims(
            MemberId memberId,
            String email,
            String role
    ) {
    }

    /**
     * refresh token 검증에 성공했을 때, 재발급 로직이 필요로 하는 최소 식별 정보만 꺼낸다.
     */
    record RefreshTokenClaims(
            AuthSessionId authSessionId,
            MemberId memberId
    ) {
    }
}
