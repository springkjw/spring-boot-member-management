package com.example.membermanagement.adapter.out.persistence.member;

import com.example.membermanagement.application.port.out.LoadMemberPort;
import com.example.membermanagement.application.port.out.SaveMemberPort;
import com.example.membermanagement.application.port.out.SearchMemberPort;
import com.example.membermanagement.domain.member.Email;
import com.example.membermanagement.domain.member.Member;
import com.example.membermanagement.domain.member.MemberId;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

/**
 * 애플리케이션은 포트만 알고, 실제 JPA 호출은 이 어댑터 안쪽으로 숨긴다.
 */
@Repository
public class MemberPersistenceAdapter implements LoadMemberPort, SaveMemberPort, SearchMemberPort {

    private final MemberJpaRepository memberJpaRepository;
    private final MemberEntityMapper memberEntityMapper;

    public MemberPersistenceAdapter(
            MemberJpaRepository memberJpaRepository,
            MemberEntityMapper memberEntityMapper
    ) {
        this.memberJpaRepository = memberJpaRepository;
        this.memberEntityMapper = memberEntityMapper;
    }

    @Override
    public Optional<Member> findById(MemberId memberId) {
        return memberJpaRepository.findById(memberId.value())
                .map(memberEntityMapper::toDomain);
    }

    @Override
    public Optional<Member> findByEmail(Email email) {
        return memberJpaRepository.findByEmail(email.value())
                .map(memberEntityMapper::toDomain);
    }

    @Override
    public Member save(Member member) {
        MemberJpaEntity savedEntity = memberJpaRepository.save(memberEntityMapper.toEntity(member));
        return memberEntityMapper.toDomain(savedEntity);
    }

    @Override
    public SearchResult search(String keyword, int page, int size) {
        Page<MemberJpaEntity> resultPage = memberJpaRepository.search(
                keyword,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"))
        );

        return new SearchResult(
                resultPage.getContent().stream()
                        .map(entity -> new com.example.membermanagement.application.port.in.SearchMembersUseCase.MemberSummary(
                                entity.getId(),
                                entity.getEmail(),
                                entity.getName(),
                                entity.getRole(),
                                entity.getStatus(),
                                entity.getCreatedAt()
                        ))
                        .toList(),
                resultPage.getNumber(),
                resultPage.getSize(),
                resultPage.getTotalElements(),
                resultPage.getTotalPages()
        );
    }
}
