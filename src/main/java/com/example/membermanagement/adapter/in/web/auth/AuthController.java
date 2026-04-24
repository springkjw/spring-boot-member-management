package com.example.membermanagement.adapter.in.web.auth;

import com.example.membermanagement.adapter.in.web.auth.request.LoginRequest;
import com.example.membermanagement.adapter.in.web.auth.request.RegisterMemberRequest;
import com.example.membermanagement.adapter.in.web.auth.response.LoginResponse;
import com.example.membermanagement.adapter.in.web.auth.response.RefreshTokenResponse;
import com.example.membermanagement.adapter.in.web.auth.response.RegisterMemberResponse;
import com.example.membermanagement.adapter.out.security.RefreshTokenCookieManager;
import com.example.membermanagement.adapter.out.security.SecurityPrincipal;
import com.example.membermanagement.application.common.ErrorCode;
import com.example.membermanagement.application.common.UseCaseException;
import com.example.membermanagement.application.port.in.LoginUseCase;
import com.example.membermanagement.application.port.in.LogoutAllSessionsUseCase;
import com.example.membermanagement.application.port.in.LogoutUseCase;
import com.example.membermanagement.application.port.in.RefreshTokenUseCase;
import com.example.membermanagement.application.port.in.RegisterMemberUseCase;
import com.example.membermanagement.bootstrap.config.JwtProperties;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 인증 관련 진입점은 이 컨트롤러에 모아 두고,
 * 실제 비즈니스 규칙은 이미 정의된 유스케이스로 위임한다.
 */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final RegisterMemberUseCase registerMemberUseCase;
    private final LoginUseCase loginUseCase;
    private final RefreshTokenUseCase refreshTokenUseCase;
    private final LogoutUseCase logoutUseCase;
    private final LogoutAllSessionsUseCase logoutAllSessionsUseCase;
    private final RefreshTokenCookieManager refreshTokenCookieManager;
    private final JwtProperties jwtProperties;

    public AuthController(
            RegisterMemberUseCase registerMemberUseCase,
            LoginUseCase loginUseCase,
            RefreshTokenUseCase refreshTokenUseCase,
            LogoutUseCase logoutUseCase,
            LogoutAllSessionsUseCase logoutAllSessionsUseCase,
            RefreshTokenCookieManager refreshTokenCookieManager,
            JwtProperties jwtProperties
    ) {
        this.registerMemberUseCase = registerMemberUseCase;
        this.loginUseCase = loginUseCase;
        this.refreshTokenUseCase = refreshTokenUseCase;
        this.logoutUseCase = logoutUseCase;
        this.logoutAllSessionsUseCase = logoutAllSessionsUseCase;
        this.refreshTokenCookieManager = refreshTokenCookieManager;
        this.jwtProperties = jwtProperties;
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterMemberResponse> register(@Valid @RequestBody RegisterMemberRequest request) {
        RegisterMemberUseCase.Result result = registerMemberUseCase.register(
                new RegisterMemberUseCase.Command(
                        request.email(),
                        request.password(),
                        request.name()
                )
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new RegisterMemberResponse(
                        result.memberId(),
                        result.email(),
                        result.name(),
                        result.role(),
                        result.status(),
                        result.createdAt()
                ));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginUseCase.Result result = loginUseCase.login(
                new LoginUseCase.Command(request.email(), request.password())
        );

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.SET_COOKIE,
                        refreshTokenCookieManager
                                .createCookie(result.refreshToken(), jwtProperties.getRefreshTokenExpirationSeconds())
                                .toString()
                )
                .body(new LoginResponse(
                        result.accessToken(),
                        result.accessTokenExpiresAt(),
                        result.memberId(),
                        result.email(),
                        result.name(),
                        result.role(),
                        result.status()
                ));
    }

    @PostMapping("/refresh")
    public ResponseEntity<RefreshTokenResponse> refresh(HttpServletRequest request) {
        String refreshToken = resolveRefreshToken(request);

        RefreshTokenUseCase.Result result = refreshTokenUseCase.refresh(
                new RefreshTokenUseCase.Command(refreshToken)
        );

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.SET_COOKIE,
                        refreshTokenCookieManager
                                .createCookie(result.refreshToken(), jwtProperties.getRefreshTokenExpirationSeconds())
                                .toString()
                )
                .body(new RefreshTokenResponse(
                        result.accessToken(),
                        result.accessTokenExpiresAt()
                ));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        String refreshToken = resolveRefreshToken(request);
        logoutUseCase.logout(new LogoutUseCase.Command(refreshToken));

        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, refreshTokenCookieManager.deleteCookie().toString())
                .build();
    }

    @PostMapping("/logout-all")
    public ResponseEntity<Void> logoutAll(@AuthenticationPrincipal SecurityPrincipal principal) {
        logoutAllSessionsUseCase.logoutAll(new LogoutAllSessionsUseCase.Command(principal.memberId()));

        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, refreshTokenCookieManager.deleteCookie().toString())
                .build();
    }

    private String resolveRefreshToken(HttpServletRequest request) {
        String refreshToken = refreshTokenCookieManager.resolveRefreshToken(request);
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new UseCaseException(
                    ErrorCode.INVALID_REFRESH_TOKEN,
                    "리프레시 토큰이 필요합니다."
            );
        }
        return refreshToken;
    }
}
