package com.example.membermanagement.adapter.out.persistence.member;

import com.example.membermanagement.domain.member.Email;
import com.example.membermanagement.domain.member.Member;
import com.example.membermanagement.domain.member.MemberId;
import com.example.membermanagement.domain.member.MemberRole;
import com.example.membermanagement.domain.member.MemberStatus;
import com.example.membermanagement.domain.member.PasswordHash;

import org.springframework.stereotype.Component;

/**
 * 도메인 모델과 JPA 엔티티를 분리한 대신, 두 표현 사이를 일관되게 오가는 매퍼가 필요하다.
 */
@Component
public class MemberEntityMapper {

    public Member toDomain(MemberJpaEntity entity) {
        return Member.restore(
                entity.getId() == null ? null : new MemberId(entity.getId()),
                new Email(entity.getEmail()),
                new PasswordHash(entity.getEncodedPassword()),
                entity.getName(),
                MemberRole.valueOf(entity.getRole()),
                MemberStatus.valueOf(entity.getStatus()),
                entity.getDeletedAt(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public MemberJpaEntity toEntity(Member member) {
        return new MemberJpaEntity(
                member.getId() == null ? null : member.getId().value(),
                member.getName(),
                member.getEmail().value(),
                member.getPasswordHash().value(),
                member.getRole().name(),
                member.getStatus().name(),
                member.getDeletedAt(),
                member.getCreatedAt(),
                member.getUpdatedAt()
        );
    }
}
