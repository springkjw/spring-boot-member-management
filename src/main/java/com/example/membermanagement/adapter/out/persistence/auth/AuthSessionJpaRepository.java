package com.example.membermanagement.adapter.out.persistence.auth;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AuthSessionJpaRepository extends JpaRepository<AuthSessionJpaEntity, Long> {

    List<AuthSessionJpaEntity> findAllByMemberId(Long memberId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update AuthSessionJpaEntity session set session.revokedAt = :now where session.id = :id and session.revokedAt is null")
    void revokeById(@Param("id") Long id, @Param("now") LocalDateTime now);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update AuthSessionJpaEntity session set session.revokedAt = :now where session.memberId = :memberId and session.revokedAt is null")
    void revokeAllByMemberId(@Param("memberId") Long memberId, @Param("now") LocalDateTime now);
}
