package com.example.membermanagement.adapter.out.security;

import com.example.membermanagement.application.port.out.TokenValidatorPort;

import java.io.IOException;
import java.util.List;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * access token을 읽어 현재 요청의 인증 주체를 SecurityContext에 채워 넣는다.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final TokenValidatorPort tokenValidatorPort;

    public JwtAuthenticationFilter(TokenValidatorPort tokenValidatorPort) {
        this.tokenValidatorPort = tokenValidatorPort;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String authorizationHeader = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            String accessToken = authorizationHeader.substring(7);
            TokenValidatorPort.AccessTokenClaims claims = tokenValidatorPort.validateAccessToken(accessToken);

            SecurityPrincipal principal = new SecurityPrincipal(
                    claims.memberId().value(),
                    claims.email(),
                    claims.role()
            );

            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                    principal,
                    null,
                    List.of(new SimpleGrantedAuthority("ROLE_" + claims.role()))
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        filterChain.doFilter(request, response);
    }
}
