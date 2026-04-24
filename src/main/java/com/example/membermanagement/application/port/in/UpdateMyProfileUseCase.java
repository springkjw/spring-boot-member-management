package com.example.membermanagement.application.port.in;

import java.time.LocalDateTime;

public interface UpdateMyProfileUseCase {

    Result updateMyProfile(Command command);

    record Command(
            Long memberId,
            String name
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
