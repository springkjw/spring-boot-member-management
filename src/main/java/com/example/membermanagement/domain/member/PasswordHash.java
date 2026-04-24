package com.example.membermanagement.domain.member;

/**
 * 비밀번호 원문이 아닌 해시값만 도메인 안쪽으로 들어오게 하기 위한 값 객체다.
 */
public record PasswordHash(String value) {

    public PasswordHash {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("비밀번호 해시는 비어 있을 수 없습니다.");
        }
    }
}
