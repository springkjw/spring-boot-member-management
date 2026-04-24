package com.example.membermanagement.application.service;

import com.example.membermanagement.application.common.ErrorCode;
import com.example.membermanagement.application.common.UseCaseException;
import com.example.membermanagement.application.port.in.RefreshTokenUseCase;
import com.example.membermanagement.application.port.out.ClockPort;
import com.example.membermanagement.application.port.out.LoadAuthSessionPort;
import com.example.membermanagement.application.port.out.LoadMemberPort;
import com.example.membermanagement.application.port.out.RefreshTokenHasherPort;
import com.example.membermanagement.application.port.out.SaveAuthSessionPort;
import com.example.membermanagement.application.port.out.TokenIssuerPort;
import com.example.membermanagement.application.port.out.TokenValidatorPort;
import com.example.membermanagement.domain.auth.AuthSession;
import com.example.membermanagement.domain.auth.RefreshTokenHash;
import com.example.membermanagement.domain.auth.TokenPair;
import com.example.membermanagement.domain.member.Member;

import java.time.ZoneOffset;

/**
 * 리프레시 토큰 재발급은 토큰 검증, 세션 검증, 회전, 저장이 끊기지 않게 한 흐름으로 묶는다.
 */
public class RefreshTokenService implements RefreshTokenUseCase {

    private final TokenValidatorPort tokenValidatorPort;
    private final LoadAuthSessionPort loadAuthSessionPort;
    private final SaveAuthSessionPort saveAuthSessionPort;
    private final LoadMemberPort loadMemberPort;
    private final TokenIssuerPort tokenIssuerPort;
    private final RefreshTokenHasherPort refreshTokenHasherPort;
    private final ClockPort clockPort;

    public RefreshTokenService(
            TokenValidatorPort tokenValidatorPort,
            LoadAuthSessionPort loadAuthSessionPort,
            SaveAuthSessionPort saveAuthSessionPort,
            LoadMemberPort loadMemberPort,
            TokenIssuerPort tokenIssuerPort,
            RefreshTokenHasherPort refreshTokenHasherPort,
            ClockPort clockPort
    ) {
        this.tokenValidatorPort = tokenValidatorPort;
        this.loadAuthSessionPort = loadAuthSessionPort;
        this.saveAuthSessionPort = saveAuthSessionPort;
        this.loadMemberPort = loadMemberPort;
        this.tokenIssuerPort = tokenIssuerPort;
        this.refreshTokenHasherPort = refreshTokenHasherPort;
        this.clockPort = clockPort;
    }

    @Override
    public Result refresh(Command command) {
        TokenValidatorPort.RefreshTokenClaims claims =
                tokenValidatorPort.validateRefreshToken(command.refreshToken());

        AuthSession authSession = loadAuthSessionPort.findById(claims.authSessionId())
                .orElseThrow(() -> new UseCaseException(
                        ErrorCode.INVALID_REFRESH_TOKEN,
                        "유효한 인증 세션을 찾을 수 없습니다."
                ));

        authSession.ensureUsableAt(clockPort.now());

        RefreshTokenHash presentedHash = refreshTokenHasherPort.hash(command.refreshToken());
        if (!authSession.getMemberId().equals(claims.memberId())) {
            authSession.revoke(clockPort.now());
            saveAuthSessionPort.save(authSession);

            throw new UseCaseException(
                    ErrorCode.REFRESH_TOKEN_REUSED,
                    "인증 세션 정보가 일치하지 않습니다."
            );
        }

        if (!authSession.getRefreshTokenHash().equals(presentedHash)) {
            authSession.revoke(clockPort.now());
            saveAuthSessionPort.save(authSession);

            throw new UseCaseException(
                    ErrorCode.REFRESH_TOKEN_REUSED,
                    "이미 교체되었거나 재사용된 리프레시 토큰입니다."
            );
        }

        Member member = loadMemberPort.findById(claims.memberId())
                .orElseThrow(() -> new UseCaseException(
                        ErrorCode.MEMBER_NOT_FOUND,
                        "회원을 찾을 수 없습니다."
                ));

        member.ensureActive();

        TokenPair tokenPair = tokenIssuerPort.issue(member, authSession.getId());
        RefreshTokenHash newRefreshTokenHash = refreshTokenHasherPort.hash(tokenPair.refreshToken());

        authSession.rotate(
                newRefreshTokenHash,
                tokenPair.refreshTokenExpiresAt().atZone(ZoneOffset.UTC).toLocalDateTime(),
                clockPort.now()
        );

        saveAuthSessionPort.save(authSession);

        return new Result(
                tokenPair.accessToken(),
                tokenPair.accessTokenExpiresAt(),
                tokenPair.refreshToken(),
                tokenPair.refreshTokenExpiresAt()
        );
    }
}
