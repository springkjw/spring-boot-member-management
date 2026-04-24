package com.example.membermanagement.adapter.in.web.member.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AdminCreateMemberRequest(
        @NotBlank(message = "이메일은 비어 있을 수 없습니다.")
        @Email(message = "올바른 이메일 형식이 아닙니다.")
        String email,

        @NotBlank(message = "비밀번호는 비어 있을 수 없습니다.")
        @Size(min = 8, message = "비밀번호는 8자 이상이어야 합니다.")
        String password,

        @NotBlank(message = "이름은 비어 있을 수 없습니다.")
        String name,

        @NotBlank(message = "권한은 비어 있을 수 없습니다.")
        @Pattern(regexp = "USER|ADMIN", message = "권한은 USER 또는 ADMIN 이어야 합니다.")
        String role
) {
}
