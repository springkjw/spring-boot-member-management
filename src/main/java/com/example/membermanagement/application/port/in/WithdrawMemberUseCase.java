package com.example.membermanagement.application.port.in;

public interface WithdrawMemberUseCase {

    void withdraw(Command command);

    record Command(Long memberId) {
    }
}
