package com.example.membermanagement.application.service;

import com.example.membermanagement.application.common.ErrorCode;
import com.example.membermanagement.application.common.UseCaseException;
import com.example.membermanagement.application.port.in.DeleteMemberByAdminUseCase;
import com.example.membermanagement.application.port.out.ClockPort;
import com.example.membermanagement.application.port.out.LoadMemberPort;
import com.example.membermanagement.application.port.out.RevokeAuthSessionPort;
import com.example.membermanagement.application.port.out.SaveMemberPort;
import com.example.membermanagement.domain.member.Member;
import com.example.membermanagement.domain.member.MemberId;

public class DeleteMemberByAdminService implements DeleteMemberByAdminUseCase {

    private final LoadMemberPort loadMemberPort;
    private final SaveMemberPort saveMemberPort;
    private final RevokeAuthSessionPort revokeAuthSessionPort;
    private final ClockPort clockPort;

    public DeleteMemberByAdminService(
            LoadMemberPort loadMemberPort,
            SaveMemberPort saveMemberPort,
            RevokeAuthSessionPort revokeAuthSessionPort,
            ClockPort clockPort
    ) {
        this.loadMemberPort = loadMemberPort;
        this.saveMemberPort = saveMemberPort;
        this.revokeAuthSessionPort = revokeAuthSessionPort;
        this.clockPort = clockPort;
    }

    @Override
    public void deleteMember(Command command) {
        MemberId memberId = new MemberId(command.memberId());
        Member member = loadMemberPort.findById(memberId)
                .orElseThrow(() -> new UseCaseException(
                        ErrorCode.MEMBER_NOT_FOUND,
                        "회원을 찾을 수 없습니다."
                ));

        member.changeStatus(com.example.membermanagement.domain.member.MemberStatus.DELETED, clockPort.now());
        saveMemberPort.save(member);
        revokeAuthSessionPort.revokeAllByMemberId(memberId);
    }
}
