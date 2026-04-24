package com.example.membermanagement.application.service;

import com.example.membermanagement.application.common.ErrorCode;
import com.example.membermanagement.application.common.UseCaseException;
import com.example.membermanagement.application.port.in.CreateMemberByAdminUseCase;
import com.example.membermanagement.application.port.out.ClockPort;
import com.example.membermanagement.application.port.out.LoadMemberPort;
import com.example.membermanagement.application.port.out.PasswordHasherPort;
import com.example.membermanagement.application.port.out.SaveMemberPort;
import com.example.membermanagement.domain.member.Email;
import com.example.membermanagement.domain.member.Member;
import com.example.membermanagement.domain.member.MemberRole;
import com.example.membermanagement.domain.member.PasswordHash;

public class CreateMemberByAdminService implements CreateMemberByAdminUseCase {

    private final LoadMemberPort loadMemberPort;
    private final SaveMemberPort saveMemberPort;
    private final PasswordHasherPort passwordHasherPort;
    private final ClockPort clockPort;

    public CreateMemberByAdminService(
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
    public Result createMember(Command command) {
        Email email = new Email(command.email());

        loadMemberPort.findByEmail(email)
                .ifPresent(existingMember -> {
                    throw new UseCaseException(
                            ErrorCode.EMAIL_ALREADY_EXISTS,
                            "이미 사용 중인 이메일입니다."
                    );
                });

        PasswordHash passwordHash = passwordHasherPort.hash(command.rawPassword());
        Member member = Member.register(null, email, passwordHash, command.name(), clockPort.now());
        member.changeRole(MemberRole.valueOf(command.role()), clockPort.now());

        Member savedMember = saveMemberPort.save(member);

        return new Result(
                savedMember.getId().value(),
                savedMember.getEmail().value(),
                savedMember.getName(),
                savedMember.getRole().name(),
                savedMember.getStatus().name(),
                savedMember.getCreatedAt()
        );
    }
}
