package com.example.membermanagement.adapter.in.web.member.response;

import java.time.LocalDateTime;

public record AdminMemberSummaryResponse(
        Long memberId,
        String email,
        String name,
        String role,
        String status,
        LocalDateTime createdAt
) {
}
