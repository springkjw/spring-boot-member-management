package com.example.membermanagement.application.port.in;

import java.time.LocalDateTime;

public interface GetMyProfileUseCase {

    Result getMyProfile(Command command);

    record Command(Long memberId) {
    }

    record Result(
            Long memberId,
            String email,
            String name,
            String role,
            String status,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
    }
}
