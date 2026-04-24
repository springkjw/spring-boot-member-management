package com.example.membermanagement.application.port.out;

import com.example.membermanagement.domain.auth.RefreshTokenHash;

public interface RefreshTokenHasherPort {

    RefreshTokenHash hash(String rawRefreshToken);
}
