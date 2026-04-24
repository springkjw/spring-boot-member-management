package com.example.membermanagement.application.port.out;

import com.example.membermanagement.domain.member.Member;

public interface SaveMemberPort {

    Member save(Member member);
}
