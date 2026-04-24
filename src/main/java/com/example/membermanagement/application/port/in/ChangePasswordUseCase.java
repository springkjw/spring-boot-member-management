package com.example.membermanagement.application.port.in;

public interface ChangePasswordUseCase {

    void changePassword(Command command);

    record Command(
            Long memberId,
            String currentPassword,
            String newPassword
    ) {
    }
}
