package com.example.membermanagement.application.port.out;

import com.example.membermanagement.domain.member.Email;
import com.example.membermanagement.domain.member.Member;
import com.example.membermanagement.domain.member.MemberId;

import java.util.Optional;

/**
 * 회원 조회가 어떤 저장 기술로 이뤄지는지 숨기는 출력 포트다.
 */
public interface LoadMemberPort {

    Optional<Member> findById(MemberId memberId);

    Optional<Member> findByEmail(Email email);
}
