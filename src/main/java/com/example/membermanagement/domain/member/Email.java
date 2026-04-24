package com.example.membermanagement.domain.member;

import java.util.regex.Pattern;

/**
 * 이메일은 회원 식별의 핵심 값이므로 문자열 그대로 두지 않고 값 객체로 감싼다.
 *
 * <p>입력 시점마다 중복된 정규화 로직이 흩어지지 않도록 trim, 소문자화, 형식 검증을 이 객체에 모은다.</p>
 */
public record Email(String value) {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    public Email(String value) {
        if (value == null) {
            throw new IllegalArgumentException("이메일은 null일 수 없습니다.");
        }

        String normalized = value.trim().toLowerCase();

        if (normalized.isBlank()) {
            throw new IllegalArgumentException("이메일은 비어 있을 수 없습니다.");
        }

        if (!EMAIL_PATTERN.matcher(normalized).matches()) {
            throw new IllegalArgumentException("올바른 이메일 형식이 아닙니다.");
        }

        this.value = normalized;
    }
}
