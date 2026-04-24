package com.example.membermanagement.application.port.in;

import java.time.LocalDateTime;

public interface CreateMemberByAdminUseCase {

    Result createMember(Command command);

    record Command(
            String email,
            String rawPassword,
            String name,
            String role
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
