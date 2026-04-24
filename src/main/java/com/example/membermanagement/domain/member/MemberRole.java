package com.example.membermanagement.domain.member;

/**
 * 회원이 수행할 수 있는 권한 범위를 도메인 안쪽에서 고정한다.
 *
 * <p>지금 단계에서는 USER/ADMIN 두 단계만 두고, 세분화된 권한 체계는
 * 유스케이스가 실제로 필요해지는 시점에 확장한다.</p>
 */
public enum MemberRole {
    USER,
    ADMIN
}
