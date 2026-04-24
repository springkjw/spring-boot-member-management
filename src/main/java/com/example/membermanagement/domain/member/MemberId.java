package com.example.membermanagement.domain.member;

/**
 * 회원 식별자를 값 객체로 감싸서 Long 원시값이 여러 계층을 무분별하게 떠다니지 않게 한다.
 */
public record MemberId(Long value) {

    public MemberId {
        if (value == null) {
            throw new IllegalArgumentException("회원 식별자는 null일 수 없습니다.");
        }

        if (value <= 0) {
            throw new IllegalArgumentException("회원 식별자는 1 이상이어야 합니다.");
        }
    }
}
