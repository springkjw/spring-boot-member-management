package com.example.membermanagement.adapter.in.web.member.response;

import java.util.List;

public record AdminMemberPageResponse(
        List<AdminMemberSummaryResponse> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
}
