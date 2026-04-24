package com.example.membermanagement.application.service;

import com.example.membermanagement.application.common.ErrorCode;
import com.example.membermanagement.application.common.UseCaseException;
import com.example.membermanagement.application.port.in.GetMyProfileUseCase;
import com.example.membermanagement.application.port.out.LoadMemberPort;
import com.example.membermanagement.domain.member.Member;
import com.example.membermanagement.domain.member.MemberId;

/**
 * 인증이 끝난 뒤 본인 정보를 조회하는 흐름은 단순해야 하므로,
 * 현재 로그인한 회원 식별자로 도메인 객체를 찾고 응답으로 변환하는 책임만 둔다.
 */
public class GetMyProfileService implements GetMyProfileUseCase {

    private final LoadMemberPort loadMemberPort;

    public GetMyProfileService(LoadMemberPort loadMemberPort) {
        this.loadMemberPort = loadMemberPort;
    }

    @Override
    public Result getMyProfile(Command command) {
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
