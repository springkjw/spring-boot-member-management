package com.example.membermanagement.adapter.in.web.member.request;

import jakarta.validation.constraints.NotBlank;

public record UpdateMyProfileRequest(
        @NotBlank(message = "이름은 비어 있을 수 없습니다.")
        String name
) {
}
