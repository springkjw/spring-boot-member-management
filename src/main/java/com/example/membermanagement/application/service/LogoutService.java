package com.example.membermanagement.application.service;

import com.example.membermanagement.application.common.ErrorCode;
import com.example.membermanagement.application.common.UseCaseException;
import com.example.membermanagement.application.port.in.LogoutUseCase;
import com.example.membermanagement.application.port.out.RevokeAuthSessionPort;
import com.example.membermanagement.application.port.out.TokenValidatorPort;

/**
 * 현재 세션 로그아웃은 refresh token으로 세션을 식별하고 폐기하는 흐름으로 단순하게 유지한다.
 */
public class LogoutService implements LogoutUseCase {

    private final TokenValidatorPort tokenValidatorPort;
    private final RevokeAuthSessionPort revokeAuthSessionPort;

    public LogoutService(
            TokenValidatorPort tokenValidatorPort,
            RevokeAuthSessionPort revokeAuthSessionPort
    ) {
        this.tokenValidatorPort = tokenValidatorPort;
        this.revokeAuthSessionPort = revokeAuthSessionPort;
    }

    @Override
    public void logout(Command command) {
        if (command.refreshToken() == null || command.refreshToken().isBlank()) {
            throw new UseCaseException(
                    ErrorCode.INVALID_REFRESH_TOKEN,
                    "리프레시 토큰이 필요합니다."
            );
        }

        TokenValidatorPort.RefreshTokenClaims claims =
                tokenValidatorPort.validateRefreshToken(command.refreshToken());

        revokeAuthSessionPort.revokeById(claims.authSessionId());
    }
}
