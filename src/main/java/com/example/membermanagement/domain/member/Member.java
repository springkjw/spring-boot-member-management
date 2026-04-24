package com.example.membermanagement.domain.member;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 회원의 상태 변화 규칙을 한곳에 모으는 순수 도메인 모델이다.
 *
 * <p>이 객체는 JPA, Spring Security, HTTP 요청과 같은 바깥 기술을 알지 못한다.
 * 대신 회원가입, 이름 변경, 권한 변경, 탈퇴처럼 회원 스스로의 규칙만 다룬다.</p>
 */
public class Member {

    private final MemberId id;
    private final Email email;
    private PasswordHash passwordHash;
    private String name;
    private MemberRole role;
    private MemberStatus status;
    private LocalDateTime deletedAt;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private Member(
            MemberId id,
            Email email,
            PasswordHash passwordHash,
            String name,
            MemberRole role,
            MemberStatus status,
            LocalDateTime deletedAt,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        this.id = id;
        this.email = Objects.requireNonNull(email);
        this.passwordHash = Objects.requireNonNull(passwordHash);
        this.name = validateName(name);
        this.role = Objects.requireNonNull(role);
        this.status = Objects.requireNonNull(status);
        this.deletedAt = deletedAt;
        this.createdAt = Objects.requireNonNull(createdAt);
        this.updatedAt = Objects.requireNonNull(updatedAt);
    }

    /**
     * 새 회원은 저장 전까지 식별자가 없을 수 있으므로 id를 null로 허용한다.
     * 저장 이후 식별자가 생긴 복원 객체는 restore를 통해 다시 조립한다.
     */
    public static Member register(
            MemberId id,
            Email email,
            PasswordHash passwordHash,
            String name,
            LocalDateTime now
    ) {
        return new Member(
                id,
                email,
                passwordHash,
                name,
                MemberRole.USER,
                MemberStatus.ACTIVE,
                null,
                now,
                now
        );
    }

    public static Member restore(
            MemberId id,
            Email email,
            PasswordHash passwordHash,
            String name,
            MemberRole role,
            MemberStatus status,
            LocalDateTime deletedAt,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        return new Member(id, email, passwordHash, name, role, status, deletedAt, createdAt, updatedAt);
    }

    public void changeName(String newName, LocalDateTime now) {
        ensureActive();
        this.name = validateName(newName);
        this.updatedAt = now;
    }

    public void changePassword(PasswordHash newPasswordHash, LocalDateTime now) {
        ensureActive();
        this.passwordHash = Objects.requireNonNull(newPasswordHash);
        this.updatedAt = now;
    }

    public void changeRole(MemberRole newRole, LocalDateTime now) {
        ensureActive();
        this.role = Objects.requireNonNull(newRole);
        this.updatedAt = now;
    }

    /**
     * 관리자 수정 흐름에서는 상태 전환을 명시적으로 다뤄야 하므로,
     * ACTIVE/DELETED 전환 규칙을 한 메서드에 모은다.
     */
    public void changeStatus(MemberStatus newStatus, LocalDateTime now) {
        Objects.requireNonNull(newStatus);

        if (newStatus == MemberStatus.ACTIVE) {
            this.status = MemberStatus.ACTIVE;
            this.deletedAt = null;
            this.updatedAt = now;
            return;
        }

        if (newStatus == MemberStatus.DELETED) {
            this.status = MemberStatus.DELETED;
            this.deletedAt = now;
            this.updatedAt = now;
        }
    }

    /**
     * 탈퇴는 레코드를 즉시 지우지 않고 상태를 DELETED로 전환한다.
     * 이렇게 해야 인증 세션 폐기, 감사 이력, 운영 판단을 함께 다루기 쉽다.
     */
    public void withdraw(LocalDateTime now) {
        ensureActive();
        this.status = MemberStatus.DELETED;
        this.deletedAt = now;
        this.updatedAt = now;
    }

    public boolean isActive() {
        return this.status == MemberStatus.ACTIVE;
    }

    public void ensureActive() {
        if (!isActive()) {
            throw new IllegalStateException("활성 상태의 회원만 처리할 수 있습니다.");
        }
    }

    private String validateName(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("이름은 비어 있을 수 없습니다.");
        }

        return value.trim();
    }

    public MemberId getId() {
        return id;
    }

    public Email getEmail() {
        return email;
    }

    public PasswordHash getPasswordHash() {
        return passwordHash;
    }

    public String getName() {
        return name;
    }

    public MemberRole getRole() {
        return role;
    }

    public MemberStatus getStatus() {
        return status;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
