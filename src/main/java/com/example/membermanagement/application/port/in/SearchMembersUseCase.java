package com.example.membermanagement.application.port.in;

import java.time.LocalDateTime;
import java.util.List;

public interface SearchMembersUseCase {

    Result searchMembers(Command command);

    record Command(
            String keyword,
            int page,
            int size
    ) {
    }

    record MemberSummary(
            Long memberId,
            String email,
            String name,
            String role,
            String status,
            LocalDateTime createdAt
    ) {
    }

    record Result(
            List<MemberSummary> content,
            int page,
            int size,
            long totalElements,
            int totalPages
    ) {
    }
}
