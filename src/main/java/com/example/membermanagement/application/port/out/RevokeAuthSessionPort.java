package com.example.membermanagement.application.port.out;

import com.example.membermanagement.domain.auth.AuthSessionId;
import com.example.membermanagement.domain.member.MemberId;

/**
 * 세션을 더 이상 사용할 수 없게 만드는 역할에 집중한다.
 * 실제 구현은 물리 삭제가 아니라 revoked_at 갱신일 수 있다.
 */
public interface RevokeAuthSessionPort {

    void revokeById(AuthSessionId authSessionId);

    void revokeAllByMemberId(MemberId memberId);
}
