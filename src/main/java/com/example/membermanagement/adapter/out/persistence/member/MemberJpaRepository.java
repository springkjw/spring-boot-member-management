package com.example.membermanagement.adapter.out.persistence.member;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * JPA 저장소는 영속성 어댑터 내부에서만 사용하고,
 * 애플리케이션 계층에는 포트 인터페이스만 노출한다.
 */
public interface MemberJpaRepository extends JpaRepository<MemberJpaEntity, Long> {

    Optional<MemberJpaEntity> findByEmail(String email);

    @Query("""
            select member
            from MemberJpaEntity member
            where (:keyword is null or :keyword = ''
                or lower(member.email) like lower(concat('%', :keyword, '%'))
                or lower(member.name) like lower(concat('%', :keyword, '%')))
            """)
    Page<MemberJpaEntity> search(@Param("keyword") String keyword, Pageable pageable);
}
