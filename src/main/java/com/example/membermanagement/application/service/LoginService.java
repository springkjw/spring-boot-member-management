package com.example.membermanagement.application.service;

import com.example.membermanagement.application.common.ErrorCode;
import com.example.membermanagement.application.common.UseCaseException;
import com.example.membermanagement.application.port.in.LoginUseCase;
import com.example.membermanagement.application.port.out.AuthSessionIdGeneratorPort;
import com.example.membermanagement.application.port.out.ClockPort;
import com.example.membermanagement.application.port.out.LoadMemberPort;
import com.example.membermanagement.application.port.out.PasswordHasherPort;
import com.example.membermanagement.application.port.out.RefreshTokenHasherPort;
import com.example.membermanagement.application.port.out.SaveAuthSessionPort;
import com.example.membermanagement.application.port.out.TokenIssuerPort;
import com.example.membermanagement.domain.auth.AuthSession;
import com.example.membermanagement.domain.auth.AuthSessionId;
import com.example.membermanagement.domain.auth.RefreshTokenHash;
import com.example.membermanagement.domain.auth.TokenPair;
import com.example.membermanagement.domain.member.Email;
import com.example.membermanagement.domain.member.Member;

import java.time.ZoneOffset;

/**
 * 로그인 시점에 access token 발급과 refresh 세션 저장을 함께 묶어,
 * 인증 흐름의 중심 규칙이 애플리케이션 계층에 남도록 한다.
 */
public class LoginService implements LoginUseCase {

    private final LoadMemberPort loadMemberPort;
    private final PasswordHasherPort passwordHasherPort;
    private final TokenIssuerPort tokenIssuerPort;
    private final RefreshTokenHasherPort refreshTokenHasherPort;
    private final SaveAuthSessionPort saveAuthSessionPort;
    private final AuthSessionIdGeneratorPort authSessionIdGeneratorPort;
    private final ClockPort clockPort;

    public LoginService(
            LoadMemberPort loadMemberPort,
            PasswordHasherPort passwordHasherPort,
            TokenIssuerPort tokenIssuerPort,
            RefreshTokenHasherPort refreshTokenHasherPort,
            SaveAuthSessionPort saveAuthSessionPort,
            AuthSessionIdGeneratorPort authSessionIdGeneratorPort,
            ClockPort clockPort
    ) {
        this.loadMemberPort = loadMemberPort;
        this.passwordHasherPort = passwordHasherPort;
        this.tokenIssuerPort = tokenIssuerPort;
        this.refreshTokenHasherPort = refreshTokenHasherPort;
        this.saveAuthSessionPort = saveAuthSessionPort;
        this.authSessionIdGeneratorPort = authSessionIdGeneratorPort;
        this.clockPort = clockPort;
    }

    @Override
    public Result login(Command command) {
        Email email = new Email(command.email());

        Member member = loadMemberPort.findByEmail(email)
                .orElseThrow(() -> new UseCaseException(
                        ErrorCode.INVALID_CREDENTIALS,
                        "이메일 또는 비밀번호가 올바르지 않습니다."
                ));

        member.ensureActive();

        boolean matches = passwordHasherPort.matches(command.rawPassword(), member.getPasswordHash());
        if (!matches) {
            throw new UseCaseException(
                    ErrorCode.INVALID_CREDENTIALS,
                    "이메일 또는 비밀번호가 올바르지 않습니다."
            );
        }

        AuthSessionId authSessionId = authSessionIdGeneratorPort.generate();
        TokenPair tokenPair = tokenIssuerPort.issue(member, authSessionId);
        RefreshTokenHash refreshTokenHash = refreshTokenHasherPort.hash(tokenPair.refreshToken());

        AuthSession authSession = AuthSession.issue(
                authSessionId,
                member.getId(),
                refreshTokenHash,
                tokenPair.refreshTokenExpiresAt().atZone(ZoneOffset.UTC).toLocalDateTime(),
                clockPort.now()
        );

        saveAuthSessionPort.save(authSession);

        return new Result(
                tokenPair.accessToken(),
                tokenPair.accessTokenExpiresAt(),
                tokenPair.refreshToken(),
                tokenPair.refreshTokenExpiresAt(),
                member.getId() != null ? member.getId().value() : null,
                member.getEmail().value(),
                member.getName(),
                member.getRole().name(),
                member.getStatus().name()
        );
    }
}
