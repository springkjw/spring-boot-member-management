package com.example.membermanagement.adapter.out.security;

/**
 * 인증이 끝난 현재 회원 정보를 컨트롤러까지 안전하게 전달하기 위한 주체 객체다.
 */
public record SecurityPrincipal(
        Long memberId,
        String email,
        String role
) {
}
