package com.example.membermanagement.bootstrap.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * JWT 발급과 검증에 필요한 운영 값을 설정 파일에서 읽어오는 프로퍼티 객체다.
 */
@ConfigurationProperties(prefix = "security.jwt")
public class JwtProperties {

    private String issuer;
    private String secret;
    private long accessTokenExpirationSeconds;
    private long refreshTokenExpirationSeconds;

    public String getIssuer() {
        return issuer;
    }

    public void setIssuer(String issuer) {
        this.issuer = issuer;
    }

    public String getSecret() {
        return secret;
    }

    public void setSecret(String secret) {
        this.secret = secret;
    }

    public long getAccessTokenExpirationSeconds() {
        return accessTokenExpirationSeconds;
    }

    public void setAccessTokenExpirationSeconds(long accessTokenExpirationSeconds) {
        this.accessTokenExpirationSeconds = accessTokenExpirationSeconds;
    }

    public long getRefreshTokenExpirationSeconds() {
        return refreshTokenExpirationSeconds;
    }

    public void setRefreshTokenExpirationSeconds(long refreshTokenExpirationSeconds) {
        this.refreshTokenExpirationSeconds = refreshTokenExpirationSeconds;
    }
}
