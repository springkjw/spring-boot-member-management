package com.example.membermanagement.application.service;

import com.example.membermanagement.application.common.ErrorCode;
import com.example.membermanagement.application.common.UseCaseException;
import com.example.membermanagement.application.port.in.RegisterMemberUseCase;
import com.example.membermanagement.application.port.out.ClockPort;
import com.example.membermanagement.application.port.out.LoadMemberPort;
import com.example.membermanagement.application.port.out.PasswordHasherPort;
import com.example.membermanagement.application.port.out.SaveMemberPort;
import com.example.membermanagement.domain.member.Email;
import com.example.membermanagement.domain.member.Member;
import com.example.membermanagement.domain.member.PasswordHash;

/**
 * 회원가입 흐름은 웹 요청이나 DB 구현보다 도메인 규칙이 먼저 오게끔 조립한다.
 */
public class RegisterMemberService implements RegisterMemberUseCase {

    private final LoadMemberPort loadMemberPort;
    private final SaveMemberPort saveMemberPort;
    private final PasswordHasherPort passwordHasherPort;
    private final ClockPort clockPort;

    public RegisterMemberService(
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
    public Result register(Command command) {
        Email email = new Email(command.email());

        loadMemberPort.findByEmail(email)
                .ifPresent(existingMember -> {
                    throw new UseCaseException(
                            ErrorCode.EMAIL_ALREADY_EXISTS,
                            "이미 사용 중인 이메일입니다."
                    );
                });

        PasswordHash passwordHash = passwordHasherPort.hash(command.rawPassword());

        Member member = Member.register(
                null,
                email,
                passwordHash,
                command.name(),
                clockPort.now()
        );

        Member savedMember = saveMemberPort.save(member);

        return new Result(
                savedMember.getId() != null ? savedMember.getId().value() : null,
                savedMember.getEmail().value(),
                savedMember.getName(),
                savedMember.getRole().name(),
                savedMember.getStatus().name(),
                savedMember.getCreatedAt()
        );
    }
}
