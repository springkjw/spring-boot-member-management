package com.example.membermanagement.adapter.in.web.member;

import com.example.membermanagement.adapter.in.web.member.request.AdminCreateMemberRequest;
import com.example.membermanagement.adapter.in.web.member.request.AdminUpdateMemberRequest;
import com.example.membermanagement.adapter.in.web.member.response.AdminMemberPageResponse;
import com.example.membermanagement.adapter.in.web.member.response.AdminMemberResponse;
import com.example.membermanagement.adapter.in.web.member.response.AdminMemberSummaryResponse;
import com.example.membermanagement.application.port.in.CreateMemberByAdminUseCase;
import com.example.membermanagement.application.port.in.DeleteMemberByAdminUseCase;
import com.example.membermanagement.application.port.in.GetMemberUseCase;
import com.example.membermanagement.application.port.in.SearchMembersUseCase;
import com.example.membermanagement.application.port.in.UpdateMemberByAdminUseCase;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/members")
public class AdminMemberController {

    private final GetMemberUseCase getMemberUseCase;
    private final SearchMembersUseCase searchMembersUseCase;
    private final CreateMemberByAdminUseCase createMemberByAdminUseCase;
    private final UpdateMemberByAdminUseCase updateMemberByAdminUseCase;
    private final DeleteMemberByAdminUseCase deleteMemberByAdminUseCase;

    public AdminMemberController(
            GetMemberUseCase getMemberUseCase,
            SearchMembersUseCase searchMembersUseCase,
            CreateMemberByAdminUseCase createMemberByAdminUseCase,
            UpdateMemberByAdminUseCase updateMemberByAdminUseCase,
            DeleteMemberByAdminUseCase deleteMemberByAdminUseCase
    ) {
        this.getMemberUseCase = getMemberUseCase;
        this.searchMembersUseCase = searchMembersUseCase;
        this.createMemberByAdminUseCase = createMemberByAdminUseCase;
        this.updateMemberByAdminUseCase = updateMemberByAdminUseCase;
        this.deleteMemberByAdminUseCase = deleteMemberByAdminUseCase;
    }

    @GetMapping("/{memberId}")
    public ResponseEntity<AdminMemberResponse> getMember(@PathVariable Long memberId) {
        GetMemberUseCase.Result result = getMemberUseCase.getMember(new GetMemberUseCase.Command(memberId));
        return ResponseEntity.ok(new AdminMemberResponse(
                result.memberId(),
                result.email(),
                result.name(),
                result.role(),
                result.status(),
                result.createdAt(),
                result.updatedAt()
        ));
    }

    @GetMapping
    public ResponseEntity<AdminMemberPageResponse> searchMembers(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        SearchMembersUseCase.Result result = searchMembersUseCase.searchMembers(
                new SearchMembersUseCase.Command(keyword, page, size)
        );

        return ResponseEntity.ok(new AdminMemberPageResponse(
                result.content().stream()
                        .map(summary -> new AdminMemberSummaryResponse(
                                summary.memberId(),
                                summary.email(),
                                summary.name(),
                                summary.role(),
                                summary.status(),
                                summary.createdAt()
                        ))
                        .toList(),
                result.page(),
                result.size(),
                result.totalElements(),
                result.totalPages()
        ));
    }

    @PostMapping
    public ResponseEntity<AdminMemberResponse> createMember(@Valid @RequestBody AdminCreateMemberRequest request) {
        CreateMemberByAdminUseCase.Result result = createMemberByAdminUseCase.createMember(
                new CreateMemberByAdminUseCase.Command(
                        request.email(),
                        request.password(),
                        request.name(),
                        request.role()
                )
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new AdminMemberResponse(
                        result.memberId(),
                        result.email(),
                        result.name(),
                        result.role(),
                        result.status(),
                        result.createdAt(),
                        result.createdAt()
                ));
    }

    @PatchMapping("/{memberId}")
    public ResponseEntity<AdminMemberResponse> updateMember(
            @PathVariable Long memberId,
            @Valid @RequestBody AdminUpdateMemberRequest request
    ) {
        UpdateMemberByAdminUseCase.Result result = updateMemberByAdminUseCase.updateMember(
                new UpdateMemberByAdminUseCase.Command(
                        memberId,
                        request.name(),
                        request.role(),
                        request.status()
                )
        );

        return ResponseEntity.ok(new AdminMemberResponse(
                result.memberId(),
                result.email(),
                result.name(),
                result.role(),
                result.status(),
                null,
                result.updatedAt()
        ));
    }

    @DeleteMapping("/{memberId}")
    public ResponseEntity<Void> deleteMember(@PathVariable Long memberId) {
        deleteMemberByAdminUseCase.deleteMember(new DeleteMemberByAdminUseCase.Command(memberId));
        return ResponseEntity.noContent().build();
    }
}
