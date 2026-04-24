package com.example.membermanagement.adapter.out.security;

import com.example.membermanagement.application.port.out.TokenIssuerPort;
import com.example.membermanagement.application.port.out.TokenValidatorPort;
import com.example.membermanagement.bootstrap.config.JwtProperties;
import com.example.membermanagement.domain.auth.AuthSessionId;
import com.example.membermanagement.domain.auth.TokenPair;
import com.example.membermanagement.domain.member.Member;
import com.example.membermanagement.domain.member.MemberId;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

import javax.crypto.SecretKey;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

/**
 * access token과 refresh token의 클레임 구성을 한곳에 모아,
 * 로그인/재발급 유스케이스가 토큰 세부 구현을 직접 알지 않게 한다.
 */
@Component
public class JwtTokenProvider implements TokenIssuerPort, TokenValidatorPort {

    private static final String TOKEN_TYPE_CLAIM = "tokenType";
    private static final String MEMBER_ID_CLAIM = "memberId";
    private static final String ROLE_CLAIM = "role";
    private static final String AUTH_SESSION_ID_CLAIM = "authSessionId";
    private static final String ACCESS_TOKEN_TYPE = "access";
    private static final String REFRESH_TOKEN_TYPE = "refresh";

    private final JwtProperties jwtProperties;
    private final SecretKey secretKey;

    public JwtTokenProvider(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
        this.secretKey = Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public TokenPair issue(Member member, AuthSessionId authSessionId) {
        Instant issuedAt = Instant.now();
        Instant accessTokenExpiresAt = issuedAt.plusSeconds(jwtProperties.getAccessTokenExpirationSeconds());
        Instant refreshTokenExpiresAt = issuedAt.plusSeconds(jwtProperties.getRefreshTokenExpirationSeconds());

        String accessToken = Jwts.builder()
                .issuer(jwtProperties.getIssuer())
                .subject(member.getEmail().value())
                .issuedAt(Date.from(issuedAt))
                .expiration(Date.from(accessTokenExpiresAt))
                .claim(TOKEN_TYPE_CLAIM, ACCESS_TOKEN_TYPE)
                .claim(MEMBER_ID_CLAIM, member.getId().value())
                .claim(ROLE_CLAIM, member.getRole().name())
                .signWith(secretKey)
                .compact();

        String refreshToken = Jwts.builder()
                .issuer(jwtProperties.getIssuer())
                .subject(member.getEmail().value())
                .issuedAt(Date.from(issuedAt))
                .expiration(Date.from(refreshTokenExpiresAt))
                .claim(TOKEN_TYPE_CLAIM, REFRESH_TOKEN_TYPE)
                .claim(MEMBER_ID_CLAIM, member.getId().value())
                .claim(AUTH_SESSION_ID_CLAIM, authSessionId.value())
                .signWith(secretKey)
                .compact();

        return new TokenPair(
                accessToken,
                refreshToken,
                accessTokenExpiresAt,
                refreshTokenExpiresAt
        );
    }

    @Override
    public AccessTokenClaims validateAccessToken(String accessToken) {
        Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(accessToken)
                .getPayload();

        String tokenType = claims.get(TOKEN_TYPE_CLAIM, String.class);
        if (!ACCESS_TOKEN_TYPE.equals(tokenType)) {
            throw new IllegalArgumentException("액세스 토큰 형식이 아닙니다.");
        }

        return new AccessTokenClaims(
                new MemberId(claims.get(MEMBER_ID_CLAIM, Long.class)),
                claims.getSubject(),
                claims.get(ROLE_CLAIM, String.class)
        );
    }

    @Override
    public RefreshTokenClaims validateRefreshToken(String refreshToken) {
        Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(refreshToken)
                .getPayload();

        String tokenType = claims.get(TOKEN_TYPE_CLAIM, String.class);
        if (!REFRESH_TOKEN_TYPE.equals(tokenType)) {
            throw new IllegalArgumentException("리프레시 토큰 형식이 아닙니다.");
        }

        Long authSessionId = claims.get(AUTH_SESSION_ID_CLAIM, Long.class);
        Long memberId = claims.get(MEMBER_ID_CLAIM, Long.class);

        return new RefreshTokenClaims(
                new AuthSessionId(authSessionId),
                new MemberId(memberId)
        );
    }
}
