package com.example.membermanagement.application.port.out;

import com.example.membermanagement.domain.auth.AuthSessionId;
import com.example.membermanagement.domain.auth.TokenPair;
import com.example.membermanagement.domain.member.Member;

public interface TokenIssuerPort {

    TokenPair issue(Member member, AuthSessionId authSessionId);
}
