package com.example.membermanagement.application.port.in;

public interface DeleteMemberByAdminUseCase {

    void deleteMember(Command command);

    record Command(Long memberId) {
    }
}
