package com.example.membermanagement.application.port.out;

import com.example.membermanagement.application.port.in.SearchMembersUseCase;

import java.util.List;

/**
 * 목록 조회는 도메인 행위라기보다 조회 모델 성격이 강하므로 별도 검색 포트로 분리한다.
 */
public interface SearchMemberPort {

    SearchResult search(String keyword, int page, int size);

    record SearchResult(
            List<SearchMembersUseCase.MemberSummary> content,
            int page,
            int size,
            long totalElements,
            int totalPages
    ) {
    }
}
