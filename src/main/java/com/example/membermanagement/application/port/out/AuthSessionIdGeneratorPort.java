package com.example.membermanagement.application.port.out;

import com.example.membermanagement.domain.auth.AuthSessionId;

public interface AuthSessionIdGeneratorPort {

    AuthSessionId generate();
}
