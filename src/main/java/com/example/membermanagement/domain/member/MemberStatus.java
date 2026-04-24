package com.example.membermanagement.domain.member;

/**
 * 회원 계정의 수명 주기를 단순하고 명확하게 유지한다.
 *
 * <p>이번 설계에서는 탈퇴를 하드 삭제가 아니라 소프트 삭제로 다루므로
 * ACTIVE, DELETED 두 상태만 먼저 선언한다.</p>
 */
public enum MemberStatus {
    ACTIVE,
    DELETED
}
