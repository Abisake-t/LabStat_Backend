package com.scube.bx.backend.features.comparator.search;

import com.scube.bx.backend.db.repository.CustomerRepository;
import com.scube.bx.backend.db.repository.ProposalRepository;
import com.scube.bx.backend.features.comparator.customer.CustomerMapper;
import com.scube.bx.backend.features.comparator.customer.CustomerWithoutProposalsDTO;
import com.scube.bx.backend.features.comparator.proposal.ProposalDTO;
import com.scube.bx.backend.features.comparator.proposal.ProposalMapper;
import com.scube.bx.backend.features.comparator.proposal.ProposalQualifier;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class SearchService {
    private final ProposalRepository proposalRepository;
    private final CustomerRepository customerRepository;
    private final ProposalMapper proposalMapper;
    private final ProposalQualifier  proposalQualifier;
    private final CustomerMapper customerMapper;
    private final SearchMapper searchMapper;

    public Page<ProposalDTO> searchProposal(@Size(max = 255) String q, Pageable pageable) {
        return proposalRepository.search(q, pageable).map( proposalMapper::toProposalDTO);
    }

    public Page<CustomerWithoutProposalsDTO> searchCustomer(@Size(max = 255) String q, Pageable pageable) {
        return customerRepository.search(q, pageable).map( customerMapper::toCustomerWithoutProposalsDTO);
    }

    public Page<GlobalSearchResult> searchGlobal(@Size(max = 255) String q, Pageable pageable) {
        Page<GlobalSearchResult> result = customerRepository.globalSearch(q, pageable).map(searchMapper::toIMPL);

        for (GlobalSearchResult item : result) {
            if (item.getEntityType().equals("proposal")) {
                item.setPrimaryDisplay(
                        proposalQualifier.getProposalId(
                                proposalRepository.findByUuidOrElseNull(item.getUuid())));

            }
        }

        return result;
    }
}
