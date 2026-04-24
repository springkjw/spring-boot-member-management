package com.example.membermanagement.adapter.out.security;

import com.example.membermanagement.bootstrap.config.RefreshCookieProperties;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

/**
 * refresh token을 HttpOnly 쿠키로 다루는 규칙을 한곳에 모아 두면,
 * 컨트롤러마다 쿠키 속성이 달라지는 문제를 막을 수 있다.
 */
@Component
public class RefreshTokenCookieManager {

    private final RefreshCookieProperties refreshCookieProperties;

    public RefreshTokenCookieManager(RefreshCookieProperties refreshCookieProperties) {
        this.refreshCookieProperties = refreshCookieProperties;
    }

    public ResponseCookie createCookie(String refreshToken, long maxAgeSeconds) {
        return ResponseCookie.from(refreshCookieProperties.getName(), refreshToken)
                .httpOnly(refreshCookieProperties.isHttpOnly())
                .secure(refreshCookieProperties.isSecure())
                .path(refreshCookieProperties.getPath())
                .sameSite(refreshCookieProperties.getSameSite())
                .maxAge(maxAgeSeconds)
                .build();
    }

    public ResponseCookie deleteCookie() {
        return ResponseCookie.from(refreshCookieProperties.getName(), "")
                .httpOnly(refreshCookieProperties.isHttpOnly())
                .secure(refreshCookieProperties.isSecure())
                .path(refreshCookieProperties.getPath())
                .sameSite(refreshCookieProperties.getSameSite())
                .maxAge(0)
                .build();
    }

    public String resolveRefreshToken(HttpServletRequest request) {
        if (request.getCookies() == null) {
            return null;
        }

        for (Cookie cookie : request.getCookies()) {
            if (refreshCookieProperties.getName().equals(cookie.getName())) {
                return cookie.getValue();
            }
        }

        return null;
    }
}
