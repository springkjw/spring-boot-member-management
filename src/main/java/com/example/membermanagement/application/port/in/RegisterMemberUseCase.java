package com.example.membermanagement.application.port.in;

import java.time.LocalDateTime;

/**
 * 회원가입 유스케이스 계약이다.
 *
 * <p>웹 요청 DTO를 바로 받지 않고 별도 커맨드로 감싸서, 컨트롤러와 유스케이스 경계를 분리한다.</p>
 */
public interface RegisterMemberUseCase {

    Result register(Command command);

    record Command(
            String email,
            String rawPassword,
            String name
    ) {
    }

    record Result(
            Long memberId,
            String email,
            String name,
            String role,
            String status,
            LocalDateTime createdAt
    ) {
    }
}
