package com.example.membermanagement.bootstrap.config;

import com.example.membermanagement.application.port.in.LoginUseCase;
import com.example.membermanagement.application.port.in.LogoutAllSessionsUseCase;
import com.example.membermanagement.application.port.in.LogoutUseCase;
import com.example.membermanagement.application.port.in.RefreshTokenUseCase;
import com.example.membermanagement.application.port.in.RegisterMemberUseCase;
import com.example.membermanagement.application.port.in.ChangePasswordUseCase;
import com.example.membermanagement.application.port.in.CreateMemberByAdminUseCase;
import com.example.membermanagement.application.port.in.DeleteMemberByAdminUseCase;
import com.example.membermanagement.application.port.in.GetMemberUseCase;
import com.example.membermanagement.application.port.in.GetMyProfileUseCase;
import com.example.membermanagement.application.port.in.SearchMembersUseCase;
import com.example.membermanagement.application.port.in.UpdateMyProfileUseCase;
import com.example.membermanagement.application.port.in.UpdateMemberByAdminUseCase;
import com.example.membermanagement.application.port.in.WithdrawMemberUseCase;
import com.example.membermanagement.application.port.out.AuthSessionIdGeneratorPort;
import com.example.membermanagement.application.port.out.ClockPort;
import com.example.membermanagement.application.port.out.LoadAuthSessionPort;
import com.example.membermanagement.application.port.out.LoadMemberPort;
import com.example.membermanagement.application.port.out.PasswordHasherPort;
import com.example.membermanagement.application.port.out.RefreshTokenHasherPort;
import com.example.membermanagement.application.port.out.RevokeAuthSessionPort;
import com.example.membermanagement.application.port.out.SaveAuthSessionPort;
import com.example.membermanagement.application.port.out.SaveMemberPort;
import com.example.membermanagement.application.port.out.SearchMemberPort;
import com.example.membermanagement.application.port.out.TokenIssuerPort;
import com.example.membermanagement.application.port.out.TokenValidatorPort;
import com.example.membermanagement.application.service.ChangePasswordService;
import com.example.membermanagement.application.service.CreateMemberByAdminService;
import com.example.membermanagement.application.service.DeleteMemberByAdminService;
import com.example.membermanagement.application.service.GetMemberService;
import com.example.membermanagement.application.service.GetMyProfileService;
import com.example.membermanagement.application.service.LoginService;
import com.example.membermanagement.application.service.LogoutAllSessionsService;
import com.example.membermanagement.application.service.LogoutService;
import com.example.membermanagement.application.service.RefreshTokenService;
import com.example.membermanagement.application.service.RegisterMemberService;
import com.example.membermanagement.application.service.SearchMembersService;
import com.example.membermanagement.application.service.UpdateMyProfileService;
import com.example.membermanagement.application.service.UpdateMemberByAdminService;
import com.example.membermanagement.application.service.WithdrawMemberService;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 애플리케이션 서비스는 Spring 어노테이션에 기대지 않고,
 * 외부 구성에서 필요한 포트 구현체를 조립해 빈으로 등록한다.
 */
@Configuration
public class AuthUseCaseConfig {

    @Bean
    public RegisterMemberUseCase registerMemberUseCase(
            LoadMemberPort loadMemberPort,
            SaveMemberPort saveMemberPort,
            PasswordHasherPort passwordHasherPort,
            ClockPort clockPort
    ) {
        return new RegisterMemberService(
                loadMemberPort,
                saveMemberPort,
                passwordHasherPort,
                clockPort
        );
    }

    @Bean
    public LoginUseCase loginUseCase(
            LoadMemberPort loadMemberPort,
            PasswordHasherPort passwordHasherPort,
            TokenIssuerPort tokenIssuerPort,
            RefreshTokenHasherPort refreshTokenHasherPort,
            SaveAuthSessionPort saveAuthSessionPort,
            AuthSessionIdGeneratorPort authSessionIdGeneratorPort,
            ClockPort clockPort
    ) {
        return new LoginService(
                loadMemberPort,
                passwordHasherPort,
                tokenIssuerPort,
                refreshTokenHasherPort,
                saveAuthSessionPort,
                authSessionIdGeneratorPort,
                clockPort
        );
    }

    @Bean
    public RefreshTokenUseCase refreshTokenUseCase(
            TokenValidatorPort tokenValidatorPort,
            LoadAuthSessionPort loadAuthSessionPort,
            SaveAuthSessionPort saveAuthSessionPort,
            LoadMemberPort loadMemberPort,
            TokenIssuerPort tokenIssuerPort,
            RefreshTokenHasherPort refreshTokenHasherPort,
            ClockPort clockPort
    ) {
        return new RefreshTokenService(
                tokenValidatorPort,
                loadAuthSessionPort,
                saveAuthSessionPort,
                loadMemberPort,
                tokenIssuerPort,
                refreshTokenHasherPort,
                clockPort
        );
    }

    @Bean
    public LogoutUseCase logoutUseCase(
            TokenValidatorPort tokenValidatorPort,
            RevokeAuthSessionPort revokeAuthSessionPort
    ) {
        return new LogoutService(tokenValidatorPort, revokeAuthSessionPort);
    }

    @Bean
    public LogoutAllSessionsUseCase logoutAllSessionsUseCase(
            RevokeAuthSessionPort revokeAuthSessionPort
    ) {
        return new LogoutAllSessionsService(revokeAuthSessionPort);
    }

    @Bean
    public GetMyProfileUseCase getMyProfileUseCase(LoadMemberPort loadMemberPort) {
        return new GetMyProfileService(loadMemberPort);
    }

    @Bean
    public UpdateMyProfileUseCase updateMyProfileUseCase(
            LoadMemberPort loadMemberPort,
            SaveMemberPort saveMemberPort,
            ClockPort clockPort
    ) {
        return new UpdateMyProfileService(loadMemberPort, saveMemberPort, clockPort);
    }

    @Bean
    public ChangePasswordUseCase changePasswordUseCase(
            LoadMemberPort loadMemberPort,
            SaveMemberPort saveMemberPort,
            PasswordHasherPort passwordHasherPort,
            ClockPort clockPort
    ) {
        return new ChangePasswordService(loadMemberPort, saveMemberPort, passwordHasherPort, clockPort);
    }

    @Bean
    public WithdrawMemberUseCase withdrawMemberUseCase(
            LoadMemberPort loadMemberPort,
            SaveMemberPort saveMemberPort,
            RevokeAuthSessionPort revokeAuthSessionPort,
            ClockPort clockPort
    ) {
        return new WithdrawMemberService(loadMemberPort, saveMemberPort, revokeAuthSessionPort, clockPort);
    }

    @Bean
    public GetMemberUseCase getMemberUseCase(LoadMemberPort loadMemberPort) {
        return new GetMemberService(loadMemberPort);
    }

    @Bean
    public SearchMembersUseCase searchMembersUseCase(SearchMemberPort searchMemberPort) {
        return new SearchMembersService(searchMemberPort);
    }

    @Bean
    public CreateMemberByAdminUseCase createMemberByAdminUseCase(
            LoadMemberPort loadMemberPort,
            SaveMemberPort saveMemberPort,
            PasswordHasherPort passwordHasherPort,
            ClockPort clockPort
    ) {
        return new CreateMemberByAdminService(loadMemberPort, saveMemberPort, passwordHasherPort, clockPort);
    }

    @Bean
    public UpdateMemberByAdminUseCase updateMemberByAdminUseCase(
            LoadMemberPort loadMemberPort,
            SaveMemberPort saveMemberPort,
            ClockPort clockPort
    ) {
        return new UpdateMemberByAdminService(loadMemberPort, saveMemberPort, clockPort);
    }

    @Bean
    public DeleteMemberByAdminUseCase deleteMemberByAdminUseCase(
            LoadMemberPort loadMemberPort,
            SaveMemberPort saveMemberPort,
            RevokeAuthSessionPort revokeAuthSessionPort,
            ClockPort clockPort
    ) {
        return new DeleteMemberByAdminService(loadMemberPort, saveMemberPort, revokeAuthSessionPort, clockPort);
    }
}
