package com.example.membermanagement.adapter.out.persistence.auth;

import com.example.membermanagement.domain.auth.AuthSession;
import com.example.membermanagement.domain.auth.AuthSessionId;
import com.example.membermanagement.domain.auth.RefreshTokenHash;
import com.example.membermanagement.domain.member.MemberId;

import org.springframework.stereotype.Component;

@Component
public class AuthSessionEntityMapper {

    public AuthSession toDomain(AuthSessionJpaEntity entity) {
        return AuthSession.restore(
                new AuthSessionId(entity.getId()),
                new MemberId(entity.getMemberId()),
                new RefreshTokenHash(entity.getRefreshTokenHash()),
                entity.getExpiresAt(),
                entity.getRevokedAt(),
                entity.getLastUsedAt(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public AuthSessionJpaEntity toEntity(AuthSession session) {
        return new AuthSessionJpaEntity(
                session.getId().value(),
                session.getMemberId().value(),
                session.getRefreshTokenHash().value(),
                session.getExpiresAt(),
                session.getRevokedAt(),
                session.getLastUsedAt(),
                session.getCreatedAt(),
                session.getUpdatedAt()
        );
    }
}
