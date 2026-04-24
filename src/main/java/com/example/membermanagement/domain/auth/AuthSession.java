package com.example.membermanagement.domain.auth;

import com.example.membermanagement.domain.member.MemberId;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 인증 세션은 리프레시 토큰의 수명과 회전 이력을 다루는 도메인 모델이다.
 *
 * <p>JWT access token은 짧게 살고, 실제 세션 제어는 이 객체가 담당한다.</p>
 */
public class AuthSession {

    private final AuthSessionId id;
    private final MemberId memberId;
    private RefreshTokenHash refreshTokenHash;
    private LocalDateTime expiresAt;
    private LocalDateTime revokedAt;
    private LocalDateTime lastUsedAt;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private AuthSession(
            AuthSessionId id,
            MemberId memberId,
            RefreshTokenHash refreshTokenHash,
            LocalDateTime expiresAt,
            LocalDateTime revokedAt,
            LocalDateTime lastUsedAt,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        this.id = Objects.requireNonNull(id);
        this.memberId = Objects.requireNonNull(memberId);
        this.refreshTokenHash = Objects.requireNonNull(refreshTokenHash);
        this.expiresAt = Objects.requireNonNull(expiresAt);
        this.revokedAt = revokedAt;
        this.lastUsedAt = lastUsedAt;
        this.createdAt = Objects.requireNonNull(createdAt);
        this.updatedAt = Objects.requireNonNull(updatedAt);
    }

    public static AuthSession issue(
            AuthSessionId id,
            MemberId memberId,
            RefreshTokenHash refreshTokenHash,
            LocalDateTime expiresAt,
            LocalDateTime now
    ) {
        return new AuthSession(id, memberId, refreshTokenHash, expiresAt, null, null, now, now);
    }

    public static AuthSession restore(
            AuthSessionId id,
            MemberId memberId,
            RefreshTokenHash refreshTokenHash,
            LocalDateTime expiresAt,
            LocalDateTime revokedAt,
            LocalDateTime lastUsedAt,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        return new AuthSession(id, memberId, refreshTokenHash, expiresAt, revokedAt, lastUsedAt, createdAt, updatedAt);
    }

    /**
     * 재발급 성공 시점에는 기존 refresh token을 계속 쓰지 않고 즉시 새 해시로 교체한다.
     * 이 규칙이 있어야 재사용 감지와 로그아웃 정책이 명확해진다.
     */
    public void rotate(RefreshTokenHash newRefreshTokenHash, LocalDateTime newExpiresAt, LocalDateTime now) {
        ensureUsableAt(now);
        this.refreshTokenHash = Objects.requireNonNull(newRefreshTokenHash);
        this.expiresAt = Objects.requireNonNull(newExpiresAt);
        this.lastUsedAt = now;
        this.updatedAt = now;
    }

    public void revoke(LocalDateTime now) {
        if (this.revokedAt == null) {
            this.revokedAt = now;
            this.updatedAt = now;
        }
    }

    public boolean isExpiredAt(LocalDateTime now) {
        return expiresAt.isBefore(now);
    }

    public boolean isRevoked() {
        return revokedAt != null;
    }

    public void ensureUsableAt(LocalDateTime now) {
        if (isRevoked()) {
            throw new IllegalStateException("이미 폐기된 인증 세션입니다.");
        }

        if (isExpiredAt(now)) {
            throw new IllegalStateException("만료된 인증 세션입니다.");
        }
    }

    public AuthSessionId getId() {
        return id;
    }

    public MemberId getMemberId() {
        return memberId;
    }

    public RefreshTokenHash getRefreshTokenHash() {
        return refreshTokenHash;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public LocalDateTime getRevokedAt() {
        return revokedAt;
    }

    public LocalDateTime getLastUsedAt() {
        return lastUsedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
