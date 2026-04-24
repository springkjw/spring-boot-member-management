package com.example.membermanagement.adapter.in.web.member.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record AdminUpdateMemberRequest(
        @NotBlank(message = "이름은 비어 있을 수 없습니다.")
        String name,

        @NotBlank(message = "권한은 비어 있을 수 없습니다.")
        @Pattern(regexp = "USER|ADMIN", message = "권한은 USER 또는 ADMIN 이어야 합니다.")
        String role,

        @NotBlank(message = "상태는 비어 있을 수 없습니다.")
        @Pattern(regexp = "ACTIVE|DELETED", message = "상태는 ACTIVE 또는 DELETED 이어야 합니다.")
        String status
) {
}
