package com.example.membermanagement.adapter.out.security;

import com.example.membermanagement.application.port.out.RefreshTokenHasherPort;
import com.example.membermanagement.domain.auth.RefreshTokenHash;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import org.springframework.stereotype.Component;

/**
 * refresh token 원문을 저장하지 않기 위해 단방향 해시로 변환한다.
 */
@Component
public class Sha256RefreshTokenHasher implements RefreshTokenHasherPort {

    @Override
    public RefreshTokenHash hash(String rawRefreshToken) {
        try {
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
            byte[] hashedBytes = messageDigest.digest(rawRefreshToken.getBytes(StandardCharsets.UTF_8));
            return new RefreshTokenHash(toHex(hashedBytes));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 해시 알고리즘을 사용할 수 없습니다.", exception);
        }
    }

    private String toHex(byte[] bytes) {
        StringBuilder builder = new StringBuilder();
        for (byte value : bytes) {
            builder.append(String.format("%02x", value));
        }
        return builder.toString();
    }
}
