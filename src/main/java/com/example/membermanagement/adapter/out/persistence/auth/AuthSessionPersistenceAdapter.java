package com.example.membermanagement.adapter.out.persistence.auth;

import com.example.membermanagement.application.port.out.ClockPort;
import com.example.membermanagement.application.port.out.LoadAuthSessionPort;
import com.example.membermanagement.application.port.out.RevokeAuthSessionPort;
import com.example.membermanagement.application.port.out.SaveAuthSessionPort;
import com.example.membermanagement.domain.auth.AuthSession;
import com.example.membermanagement.domain.auth.AuthSessionId;
import com.example.membermanagement.domain.member.MemberId;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/**
 * 인증 세션 저장소 구현을 한곳에 모아, 로그인/재발급/로그아웃 유스케이스가 같은 규칙을 공유하게 한다.
 */
@Repository
@Transactional
public class AuthSessionPersistenceAdapter implements LoadAuthSessionPort, SaveAuthSessionPort, RevokeAuthSessionPort {

    private final AuthSessionJpaRepository authSessionJpaRepository;
    private final AuthSessionEntityMapper authSessionEntityMapper;
    private final ClockPort clockPort;

    public AuthSessionPersistenceAdapter(
            AuthSessionJpaRepository authSessionJpaRepository,
            AuthSessionEntityMapper authSessionEntityMapper,
            ClockPort clockPort
    ) {
        this.authSessionJpaRepository = authSessionJpaRepository;
        this.authSessionEntityMapper = authSessionEntityMapper;
        this.clockPort = clockPort;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AuthSession> findById(AuthSessionId authSessionId) {
        return authSessionJpaRepository.findById(authSessionId.value())
                .map(authSessionEntityMapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuthSession> findAllByMemberId(MemberId memberId) {
        return authSessionJpaRepository.findAllByMemberId(memberId.value())
                .stream()
                .map(authSessionEntityMapper::toDomain)
                .toList();
    }

    @Override
    public AuthSession save(AuthSession authSession) {
        AuthSessionJpaEntity savedEntity = authSessionJpaRepository.save(authSessionEntityMapper.toEntity(authSession));
        return authSessionEntityMapper.toDomain(savedEntity);
    }

    @Override
    public void revokeById(AuthSessionId authSessionId) {
        authSessionJpaRepository.revokeById(authSessionId.value(), clockPort.now());
    }

    @Override
    public void revokeAllByMemberId(MemberId memberId) {
        authSessionJpaRepository.revokeAllByMemberId(memberId.value(), clockPort.now());
    }
}
