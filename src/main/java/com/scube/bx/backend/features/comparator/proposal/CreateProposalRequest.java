package com.scube.bx.backend.features.comparator.proposal;

import com.scube.bx.backend.db.entity.Customer;
import com.scube.bx.backend.features.comparator.quote.CreateQuoteDTO;
import lombok.Builder;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;

@Data
@Builder
public class CreateProposalRequest {
    private Customer customer;
    private MultipartFile rtqFile;
    private Optional<CreateQuoteDTO> currentQuote;
    private ProposalDetails proposalDetails;
}