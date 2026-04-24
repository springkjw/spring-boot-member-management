package com.example.membermanagement.adapter.in.web.member;

import com.example.membermanagement.adapter.in.web.member.request.ChangePasswordRequest;
import com.example.membermanagement.adapter.in.web.member.request.UpdateMyProfileRequest;
import com.example.membermanagement.adapter.in.web.member.response.MyProfileResponse;
import com.example.membermanagement.adapter.in.web.member.response.UpdateMyProfileResponse;
import com.example.membermanagement.adapter.out.security.SecurityPrincipal;
import com.example.membermanagement.application.port.in.ChangePasswordUseCase;
import com.example.membermanagement.application.port.in.GetMyProfileUseCase;
import com.example.membermanagement.application.port.in.UpdateMyProfileUseCase;
import com.example.membermanagement.application.port.in.WithdrawMemberUseCase;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 본인 전용 회원 기능은 현재 인증 주체를 기준으로만 동작하도록 분리한다.
 */
@RestController
@RequestMapping("/api/v1/members/me")
public class MyMemberController {

    private final GetMyProfileUseCase getMyProfileUseCase;
    private final UpdateMyProfileUseCase updateMyProfileUseCase;
    private final ChangePasswordUseCase changePasswordUseCase;
    private final WithdrawMemberUseCase withdrawMemberUseCase;

    public MyMemberController(
            GetMyProfileUseCase getMyProfileUseCase,
            UpdateMyProfileUseCase updateMyProfileUseCase,
            ChangePasswordUseCase changePasswordUseCase,
            WithdrawMemberUseCase withdrawMemberUseCase
    ) {
        this.getMyProfileUseCase = getMyProfileUseCase;
        this.updateMyProfileUseCase = updateMyProfileUseCase;
        this.changePasswordUseCase = changePasswordUseCase;
        this.withdrawMemberUseCase = withdrawMemberUseCase;
    }

    @GetMapping
    public ResponseEntity<MyProfileResponse> getMyProfile(@AuthenticationPrincipal SecurityPrincipal principal) {
        GetMyProfileUseCase.Result result = getMyProfileUseCase.getMyProfile(
                new GetMyProfileUseCase.Command(principal.memberId())
        );

        return ResponseEntity.ok(new MyProfileResponse(
                result.memberId(),
                result.email(),
                result.name(),
                result.role(),
                result.status(),
                result.createdAt(),
                result.updatedAt()
        ));
    }

    @PatchMapping
    public ResponseEntity<UpdateMyProfileResponse> updateMyProfile(
            @AuthenticationPrincipal SecurityPrincipal principal,
            @Valid @RequestBody UpdateMyProfileRequest request
    ) {
        UpdateMyProfileUseCase.Result result = updateMyProfileUseCase.updateMyProfile(
                new UpdateMyProfileUseCase.Command(principal.memberId(), request.name())
        );

        return ResponseEntity.ok(new UpdateMyProfileResponse(
                result.memberId(),
                result.email(),
                result.name(),
                result.role(),
                result.status(),
                result.updatedAt()
        ));
    }

    @PatchMapping("/password")
    public ResponseEntity<Void> changePassword(
            @AuthenticationPrincipal SecurityPrincipal principal,
            @Valid @RequestBody ChangePasswordRequest request
    ) {
        changePasswordUseCase.changePassword(
                new ChangePasswordUseCase.Command(
                        principal.memberId(),
                        request.currentPassword(),
                        request.newPassword()
                )
        );

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    public ResponseEntity<Void> withdraw(@AuthenticationPrincipal SecurityPrincipal principal) {
        withdrawMemberUseCase.withdraw(new WithdrawMemberUseCase.Command(principal.memberId()));
        return ResponseEntity.noContent().build();
    }
}
