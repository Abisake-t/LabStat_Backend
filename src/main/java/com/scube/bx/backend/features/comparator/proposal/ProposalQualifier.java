package com.scube.bx.backend.features.comparator.proposal;

import com.scube.bx.backend.db.entity.Proposal;
import com.scube.bx.backend.features.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.mapstruct.Named;
import org.springframework.stereotype.Component;

import static org.apache.commons.lang3.StringUtils.defaultString;

@Component
@RequiredArgsConstructor
public class ProposalQualifier {
    private final UserService userService;

    @Named("toProposalId")
    public String getProposalId(Proposal proposal) {
        return trimString(userService.getActiveTenant(), 6)
                + "-" + trimString(proposal.getCustomer().getName(), 6)
                + "-" + proposal.getId();
    }

    private static String trimString(String input, int maxLength) {
        input = removeNonAlphanumeric(input);
        return input.length() > maxLength ? input.substring(0, maxLength) : input;
    }

    private static String removeNonAlphanumeric(String input) {
        input = defaultString(input);
        return input.replaceAll("[^a-zA-Z0-9]", "");
    }
}
