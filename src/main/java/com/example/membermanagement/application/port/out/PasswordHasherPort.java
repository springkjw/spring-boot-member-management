package com.example.membermanagement.application.port.out;

import com.example.membermanagement.domain.member.PasswordHash;

public interface PasswordHasherPort {

    PasswordHash hash(String rawPassword);

    boolean matches(String rawPassword, PasswordHash passwordHash);
}
