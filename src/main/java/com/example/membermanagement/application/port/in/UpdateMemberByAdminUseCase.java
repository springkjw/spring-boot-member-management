package com.example.membermanagement.application.port.in;

import java.time.LocalDateTime;

public interface UpdateMemberByAdminUseCase {

    Result updateMember(Command command);

    record Command(
            Long memberId,
            String name,
            String role,
            String status
    ) {
    }

    record Result(
            Long memberId,
            String email,
            String name,
            String role,
            String status,
            LocalDateTime updatedAt
    ) {
    }
}
