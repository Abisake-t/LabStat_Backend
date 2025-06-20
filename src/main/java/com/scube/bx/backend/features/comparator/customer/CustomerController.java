package com.scube.bx.backend.features.comparator.customer;

import com.scube.bx.backend.db.entity.Customer;
import com.scube.bx.backend.features.comparator.proposal.CreateProposalRequest;
import com.scube.bx.backend.features.comparator.proposal.ProposalDTO;
import com.scube.bx.backend.features.comparator.proposal.ProposalDetails;
import com.scube.bx.backend.features.comparator.proposal.ProposalMapper;
import com.scube.bx.backend.features.permissions.Permissions;
import com.scube.bx.backend.features.validation.ValidationService;
import com.scube.lib.misc.annotations.validation.NoValidation;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

import static com.scube.bx.backend.features.validation.ComparatorValidationUtil.validateAndParse;

@RestController
@RequestMapping("customer")
@Slf4j
@Validated
@RequiredArgsConstructor
public class CustomerController {
    private final CustomerService customerService;
    private final CustomerMapper customerMapper;
    private final ProposalMapper proposalMapper;
    private final ValidationService validationService;

    @GetMapping
    @RolesAllowed(Permissions.Customer.GET_ALL)
    public Page<?> getAll(@PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable, @RequestParam(defaultValue = "true") Boolean includeProposals) {
        return includeProposals
                ? customerService.findAll(pageable).map(customerMapper::toDTO)
                : customerService.findAllWithoutProposals(pageable).map(customerMapper::toCustomerWithoutProposalsDTO);
    }

    @GetMapping("/{customerUuid}")
    @RolesAllowed(Permissions.Customer.GET)
    public ICustomerDTO get(@NotNull @PathVariable UUID customerUuid,
                           @RequestParam(value="includeProposals", required = false) Boolean includeProposals) {
        Customer customer =  customerService.findByUuidOrThrow(customerUuid);
        if (includeProposals != null && !includeProposals) {
            return customerMapper.toCustomerWithoutProposalsDTO(customer);
        }
        return customerMapper.toDTO(customer);
    }

    @PostMapping
    @RolesAllowed(Permissions.Customer.CREATE)
    public CustomerDTO create(@Valid @RequestBody CustomerDetails customerDetails) {
        return customerMapper.toDTO(customerService.getOrCreateCustomer(customerDetails));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE, path="create-by-rtq")
    @RolesAllowed(Permissions.Customer.CREATE)
    public CustomerDTO createV2(@RequestPart MultipartFile rtqFile) {
        return customerService.createCustomerByRTQ(rtqFile);
    }

    @PutMapping("/{customerUuid}")
    @RolesAllowed(Permissions.Customer.UPDATE)
    public CustomerDTO update(@NotNull @PathVariable UUID customerUuid, @Valid @RequestBody CustomerDetails customerDetails) {
        return customerMapper.toDTO(customerService.update(customerUuid, customerDetails));
    }

    @DeleteMapping("/{customerUuid}")
    @RolesAllowed(Permissions.Customer.DELETE)
    public void delete(@PathVariable @NotNull UUID customerUuid) {
        customerService.deleteByUuid(customerUuid);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE, path="{customerUuid}/proposal")
    @ResponseStatus(HttpStatus.OK)
    @SneakyThrows
    @RolesAllowed(Permissions.Proposal.CREATE)
    public ProposalDTO addProposal(@NotNull @PathVariable UUID customerUuid,
                                   @RequestPart(required = false) MultipartFile rtqFile,
                                   @RequestPart(required = false) @NoValidation String proposalDetails,
                                   @RequestPart(name = "currentQuote", required = false) List<MultipartFile> currentQuote,
                                   @RequestPart(name = "currentQuoteMetadata", required = false) @NoValidation String currentQuoteMetadata) {
        var request = CreateProposalRequest.builder()
                .rtqFile(rtqFile)
                .currentQuote(validationService.validateAndParseQuoteFileMetadata(currentQuoteMetadata, currentQuote))
                .proposalDetails(currentQuote == null ? validateAndParse(proposalDetails, ProposalDetails.class) : new ProposalDetails())
                .build();

        return proposalMapper.toProposalDTO(
                customerService.createForExistingCustomer(customerUuid, request));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE, path="v2/{customerUuid}/proposal")
    @ResponseStatus(HttpStatus.OK)
    @SneakyThrows
    @RolesAllowed(Permissions.Proposal.CREATE)
    public ProposalDTO addProposalV2(@NotNull @PathVariable UUID customerUuid,
                                   @RequestPart(required = false) MultipartFile rtqFile,
                                   @RequestPart(required = false) @NoValidation String proposalDetails,
                                   @RequestPart(name = "currentQuote", required = false) List<MultipartFile> currentQuote,
                                   @RequestPart(name = "currentQuoteMetadata", required = false) @NoValidation String currentQuoteMetadata) {
        if  (rtqFile == null && currentQuote == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Either RTQ file or current quote must be provided");
        }

        var request = CreateProposalRequest.builder()
                .rtqFile(rtqFile)
                .currentQuote(validationService.validateAndParseQuoteFileMetadata(currentQuoteMetadata, currentQuote))
                .proposalDetails(validateAndParse(proposalDetails, ProposalDetails.class))
                .build();

        return customerService.addProposal(customerUuid, request);
    }
}