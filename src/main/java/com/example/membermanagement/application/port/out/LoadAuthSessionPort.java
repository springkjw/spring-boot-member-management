package com.example.membermanagement.application.port.out;

import com.example.membermanagement.domain.auth.AuthSession;
import com.example.membermanagement.domain.auth.AuthSessionId;
import com.example.membermanagement.domain.member.MemberId;

import java.util.List;
import java.util.Optional;

public interface LoadAuthSessionPort {

    Optional<AuthSession> findById(AuthSessionId authSessionId);

    List<AuthSession> findAllByMemberId(MemberId memberId);
}
