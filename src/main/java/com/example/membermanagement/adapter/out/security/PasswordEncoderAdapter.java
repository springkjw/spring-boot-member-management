package com.example.membermanagement.adapter.out.security;

import com.example.membermanagement.application.port.out.PasswordHasherPort;
import com.example.membermanagement.domain.member.PasswordHash;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 비밀번호 해시 정책은 Spring Security 구현체를 사용하되,
 * 애플리케이션 계층에는 PasswordHasherPort만 보이게 한다.
 */
@Component
public class PasswordEncoderAdapter implements PasswordHasherPort {

    private final PasswordEncoder passwordEncoder;

    public PasswordEncoderAdapter(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public PasswordHash hash(String rawPassword) {
        return new PasswordHash(passwordEncoder.encode(rawPassword));
    }

    @Override
    public boolean matches(String rawPassword, PasswordHash passwordHash) {
        return passwordEncoder.matches(rawPassword, passwordHash.value());
    }
}
