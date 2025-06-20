package com.scube.bx.backend.config;

import com.scube.auth.library.ITokenService;
import com.scube.bx.backend.features.comparator.proposal.ProposalService;
import com.scube.bx.backend.features.comparator.quote.QuoteService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.UUID;

@Slf4j
@RequiredArgsConstructor
public class MySecurityExpressionRoot extends MyMethodSecurityExpressionRoot {
    private final ITokenService tokenService;
    private final ProposalService proposalService;
    private final QuoteService quoteService;

    @Override
    public ITokenService getTokenService() {
        return tokenService;
    }

    public boolean hasPermission(String permission) {
        log.info("Checking if user: {} has permission: {}", getLoggedInUsername(), permission);
        return hasAuthority(permission);
    }

    public boolean isOwnerOfProposal(UUID proposalUuid) {
        var userId = getLoggedInUserId();
        if (userId == null) return false;

        var proposal = proposalService.findByUuid(proposalUuid);

        if (proposal.isPresent()) {
            return proposal.get().getUser().getUuid().equals(userId);
        }
        return false;
    }

    public boolean isOwnerOfQuote(UUID quoteUuid) {
        var userId = getLoggedInUserId();
        if (userId == null) return false;

        var quote = quoteService.findByUuid(quoteUuid);

        if (quote.isPresent()) {
            return quote.get().getPlan().getProposal().getUser().getUuid().equals(userId);
        }
        return false;
    }
}