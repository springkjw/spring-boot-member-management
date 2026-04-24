package com.example.membermanagement.application.service;

import com.example.membermanagement.application.port.in.LogoutAllSessionsUseCase;
import com.example.membermanagement.application.port.out.RevokeAuthSessionPort;
import com.example.membermanagement.domain.member.MemberId;

/**
 * 전체 기기 로그아웃은 회원의 refresh 세션 전부를 폐기해서 처리한다.
 */
public class LogoutAllSessionsService implements LogoutAllSessionsUseCase {

    private final RevokeAuthSessionPort revokeAuthSessionPort;

    public LogoutAllSessionsService(RevokeAuthSessionPort revokeAuthSessionPort) {
        this.revokeAuthSessionPort = revokeAuthSessionPort;
    }

    @Override
    public void logoutAll(Command command) {
        MemberId memberId = new MemberId(command.memberId());
        revokeAuthSessionPort.revokeAllByMemberId(memberId);
    }
}
