package com.example.membermanagement.adapter.in.web.auth.response;

import java.time.LocalDateTime;

public record RegisterMemberResponse(
        Long memberId,
        String email,
        String name,
        String role,
        String status,
        LocalDateTime createdAt
) {
}
