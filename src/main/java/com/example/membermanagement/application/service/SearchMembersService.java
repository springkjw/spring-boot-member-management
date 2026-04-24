package com.example.membermanagement.application.service;

import com.example.membermanagement.application.port.in.SearchMembersUseCase;
import com.example.membermanagement.application.port.out.SearchMemberPort;

public class SearchMembersService implements SearchMembersUseCase {

    private final SearchMemberPort searchMemberPort;

    public SearchMembersService(SearchMemberPort searchMemberPort) {
        this.searchMemberPort = searchMemberPort;
    }

    @Override
    public Result searchMembers(Command command) {
        SearchMemberPort.SearchResult searchResult = searchMemberPort.search(
                command.keyword(),
                command.page(),
                command.size()
        );

        return new Result(
                searchResult.content(),
                searchResult.page(),
                searchResult.size(),
                searchResult.totalElements(),
                searchResult.totalPages()
        );
    }
}
