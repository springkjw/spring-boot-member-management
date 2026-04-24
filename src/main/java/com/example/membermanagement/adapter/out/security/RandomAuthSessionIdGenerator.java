package com.example.membermanagement.adapter.out.security;

import com.example.membermanagement.application.port.out.AuthSessionIdGeneratorPort;
import com.example.membermanagement.domain.auth.AuthSessionId;

import java.security.SecureRandom;

import org.springframework.stereotype.Component;

/**
 * 인증 세션 식별자는 외부에서 추측하기 어렵도록 예측 불가능한 값으로 생성한다.
 */
@Component
public class RandomAuthSessionIdGenerator implements AuthSessionIdGeneratorPort {

    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    public AuthSessionId generate() {
        return new AuthSessionId(secureRandom.nextLong(1, Long.MAX_VALUE));
    }
}
