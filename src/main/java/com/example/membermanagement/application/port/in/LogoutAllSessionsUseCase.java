package com.example.membermanagement.application.port.in;

public interface LogoutAllSessionsUseCase {

    void logoutAll(Command command);

    record Command(Long memberId) {
    }
}
