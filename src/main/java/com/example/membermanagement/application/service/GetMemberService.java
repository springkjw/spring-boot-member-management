package com.example.membermanagement.application.service;

import com.example.membermanagement.application.common.ErrorCode;
import com.example.membermanagement.application.common.UseCaseException;
import com.example.membermanagement.application.port.in.GetMemberUseCase;
import com.example.membermanagement.application.port.out.LoadMemberPort;
import com.example.membermanagement.domain.member.Member;
import com.example.membermanagement.domain.member.MemberId;

public class GetMemberService implements GetMemberUseCase {

    private final LoadMemberPort loadMemberPort;

    public GetMemberService(LoadMemberPort loadMemberPort) {
        this.loadMemberPort = loadMemberPort;
    }

    @Override
    public Result getMember(Command command) {
        Member member = loadMemberPort.findById(new MemberId(command.memberId()))
                .orElseThrow(() -> new UseCaseException(
                        ErrorCode.MEMBER_NOT_FOUND,
                        "회원을 찾을 수 없습니다."
                ));

        return new Result(
                member.getId().value(),
                member.getEmail().value(),
                member.getName(),
                member.getRole().name(),
                member.getStatus().name(),
                member.getCreatedAt(),
                member.getUpdatedAt()
        );
    }
}
