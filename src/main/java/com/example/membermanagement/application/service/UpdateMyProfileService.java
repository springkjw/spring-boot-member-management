package com.example.membermanagement.application.service;

import com.example.membermanagement.application.common.ErrorCode;
import com.example.membermanagement.application.common.UseCaseException;
import com.example.membermanagement.application.port.in.UpdateMyProfileUseCase;
import com.example.membermanagement.application.port.out.ClockPort;
import com.example.membermanagement.application.port.out.LoadMemberPort;
import com.example.membermanagement.application.port.out.SaveMemberPort;
import com.example.membermanagement.domain.member.Member;
import com.example.membermanagement.domain.member.MemberId;

public class UpdateMyProfileService implements UpdateMyProfileUseCase {

    private final LoadMemberPort loadMemberPort;
    private final SaveMemberPort saveMemberPort;
    private final ClockPort clockPort;

    public UpdateMyProfileService(
            LoadMemberPort loadMemberPort,
            SaveMemberPort saveMemberPort,
            ClockPort clockPort
    ) {
        this.loadMemberPort = loadMemberPort;
        this.saveMemberPort = saveMemberPort;
        this.clockPort = clockPort;
    }

    @Override
    public Result updateMyProfile(Command command) {
        Member member = loadMemberPort.findById(new MemberId(command.memberId()))
                .orElseThrow(() -> new UseCaseException(
                        ErrorCode.MEMBER_NOT_FOUND,
                        "회원을 찾을 수 없습니다."
                ));

        member.changeName(command.name(), clockPort.now());
        Member savedMember = saveMemberPort.save(member);

        return new Result(
                savedMember.getId().value(),
                savedMember.getEmail().value(),
                savedMember.getName(),
                savedMember.getRole().name(),
                savedMember.getStatus().name(),
                savedMember.getUpdatedAt()
        );
    }
}
