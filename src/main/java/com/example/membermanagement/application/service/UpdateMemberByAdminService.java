package com.example.membermanagement.application.service;

import com.example.membermanagement.application.common.ErrorCode;
import com.example.membermanagement.application.common.UseCaseException;
import com.example.membermanagement.application.port.in.UpdateMemberByAdminUseCase;
import com.example.membermanagement.application.port.out.ClockPort;
import com.example.membermanagement.application.port.out.LoadMemberPort;
import com.example.membermanagement.application.port.out.SaveMemberPort;
import com.example.membermanagement.domain.member.Member;
import com.example.membermanagement.domain.member.MemberId;
import com.example.membermanagement.domain.member.MemberRole;
import com.example.membermanagement.domain.member.MemberStatus;

public class UpdateMemberByAdminService implements UpdateMemberByAdminUseCase {

    private final LoadMemberPort loadMemberPort;
    private final SaveMemberPort saveMemberPort;
    private final ClockPort clockPort;

    public UpdateMemberByAdminService(
            LoadMemberPort loadMemberPort,
            SaveMemberPort saveMemberPort,
            ClockPort clockPort
    ) {
        this.loadMemberPort = loadMemberPort;
        this.saveMemberPort = saveMemberPort;
        this.clockPort = clockPort;
    }

    @Override
    public Result updateMember(Command command) {
        Member member = loadMemberPort.findById(new MemberId(command.memberId()))
                .orElseThrow(() -> new UseCaseException(
                        ErrorCode.MEMBER_NOT_FOUND,
                        "회원을 찾을 수 없습니다."
                ));

        MemberStatus targetStatus = MemberStatus.valueOf(command.status());

        if (targetStatus == MemberStatus.ACTIVE && !member.isActive()) {
            member.changeStatus(MemberStatus.ACTIVE, clockPort.now());
        }

        member.changeName(command.name(), clockPort.now());
        member.changeRole(MemberRole.valueOf(command.role()), clockPort.now());

        if (targetStatus == MemberStatus.DELETED) {
            member.changeStatus(MemberStatus.DELETED, clockPort.now());
        }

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
