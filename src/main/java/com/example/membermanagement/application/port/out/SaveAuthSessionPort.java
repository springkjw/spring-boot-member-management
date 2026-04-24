package com.example.membermanagement.application.port.out;

import com.example.membermanagement.domain.auth.AuthSession;

public interface SaveAuthSessionPort {

    AuthSession save(AuthSession authSession);
}
