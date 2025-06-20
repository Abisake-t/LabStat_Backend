package com.scube.bx.backend.features.comparator.search;

import com.scube.bx.backend.features.comparator.customer.CustomerWithoutProposalsDTO;
import com.scube.bx.backend.features.comparator.proposal.ProposalDTO;
import com.scube.bx.backend.features.permissions.Permissions;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("search")
@Slf4j
@Validated
@RequiredArgsConstructor
public class SearchController {
    private final SearchService searchService;

    @PostMapping("proposal")
    @ResponseStatus(HttpStatus.OK)
    @RolesAllowed(Permissions.Search.SEARCH_PROPOSAL)
    public Page<ProposalDTO> searchProposal(@RequestParam("q") @Size(max = 255) String q, Pageable pageable) {
        return searchService.searchProposal(q, pageable);
    }

    @PostMapping("customer")
    @ResponseStatus(HttpStatus.OK)
    @RolesAllowed({Permissions.Search.SEARCH_CUSTOMER})
    public Page<CustomerWithoutProposalsDTO> searchCustomer(@RequestParam("q") @Size(max = 255) String q, Pageable pageable) {
        return searchService.searchCustomer(q, pageable);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.OK)
    @RolesAllowed({Permissions.Search.SEARCH_GLOBAL})
    public Page<GlobalSearchResult> searchGlobal(@RequestParam("q") @Size(max = 255) String q, Pageable pageable) {
        return searchService.searchGlobal(q, pageable);
    }
}
