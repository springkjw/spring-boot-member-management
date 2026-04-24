package com.example.membermanagement.application.service;

import com.example.membermanagement.application.common.ErrorCode;
import com.example.membermanagement.application.common.UseCaseException;
import com.example.membermanagement.application.port.in.ChangePasswordUseCase;
import com.example.membermanagement.application.port.out.ClockPort;
import com.example.membermanagement.application.port.out.LoadMemberPort;
import com.example.membermanagement.application.port.out.PasswordHasherPort;
import com.example.membermanagement.application.port.out.SaveMemberPort;
import com.example.membermanagement.domain.member.Member;
import com.example.membermanagement.domain.member.MemberId;
import com.example.membermanagement.domain.member.PasswordHash;

public class ChangePasswordService implements ChangePasswordUseCase {

    private final LoadMemberPort loadMemberPort;
    private final SaveMemberPort saveMemberPort;
    private final PasswordHasherPort passwordHasherPort;
    private final ClockPort clockPort;

    public ChangePasswordService(
            LoadMemberPort loadMemberPort,
            SaveMemberPort saveMemberPort,
            PasswordHasherPort passwordHasherPort,
            ClockPort clockPort
    ) {
        this.loadMemberPort = loadMemberPort;
        this.saveMemberPort = saveMemberPort;
        this.passwordHasherPort = passwordHasherPort;
        this.clockPort = clockPort;
    }

    @Override
    public void changePassword(Command command) {
        Member member = loadMemberPort.findById(new MemberId(command.memberId()))
                .orElseThrow(() -> new UseCaseException(
                        ErrorCode.MEMBER_NOT_FOUND,
                        "회원을 찾을 수 없습니다."
                ));

        if (!passwordHasherPort.matches(command.currentPassword(), member.getPasswordHash())) {
            throw new UseCaseException(
                    ErrorCode.PASSWORD_MISMATCH,
                    "현재 비밀번호가 일치하지 않습니다."
            );
        }

        PasswordHash newPasswordHash = passwordHasherPort.hash(command.newPassword());
        member.changePassword(newPasswordHash, clockPort.now());
        saveMemberPort.save(member);
    }
}
