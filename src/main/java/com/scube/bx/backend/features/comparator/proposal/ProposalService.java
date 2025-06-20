package com.scube.bx.backend.features.comparator.proposal;

import com.scube.audit.auditable.services.AuditableEntityService;
import com.scube.bx.backend.db.entity.*;
import com.scube.bx.backend.db.repository.CarrierRepository;
import com.scube.bx.backend.db.repository.ProposalRepository;
import com.scube.bx.backend.features.comparator.employee_class.EmployeeClassCreateDTO;
import com.scube.bx.backend.features.comparator.plan.CreatePlanRequest;
import com.scube.bx.backend.features.comparator.plan.PlanService;
import com.scube.bx.backend.features.document_storage.DocumentStorageService;
import com.scube.bx.backend.features.document_storage.ParallelUploadResult;
import com.scube.bx.backend.features.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.IntStream;

import static com.scube.bx.backend.features.comparator.util.LoggingUtil.logCurrentMethod;
import static com.scube.bx.backend.features.schema.JsonSchemaUtil.generateEmptyMapInstance;
import static io.micrometer.common.util.StringUtils.isEmpty;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProposalService  extends AuditableEntityService<Long, Proposal, ProposalRepository>  {
    private final UserService userService;
    private final PlanService planService;
    private final DocumentStorageService documentStorageService;
    private final CarrierRepository carrierRepository;

    public Proposal createProposal(Customer customer, User user, UUID rtqFileUuid, ProposalDetails proposalDetails) {
        logCurrentMethod();

        Proposal proposal = new Proposal();
        proposal.setStatus(Proposal.Status.OPEN);
        proposal.setUser(user);
        proposal.setCustomer(customer);
        proposal.setRtqFileUuid(rtqFileUuid);
        proposal.setProposalDetails(proposalDetails);
        proposal.setBackendRtqExtraction(false);
        proposal.setDetailsConfirmed(true);
        proposal = repository.save(proposal);

        return proposal;
    }

    public Proposal createProposal(User user, UUID rtqFileUuid, ProposalDetails proposalDetails) {
        logCurrentMethod();

        Proposal proposal = new Proposal();
        proposal.setStatus(Proposal.Status.OPEN);
        proposal.setUser(user);
        proposal.setRtqFileUuid(rtqFileUuid);
        proposal.setProposalDetails(proposalDetails);

        return proposal;
    }

    public Proposal create(CreateProposalRequest request) {
        User user = userService.getOrCreateUser();

        request.getProposalDetails().getCarrierInformation().setCurrentCarrier(
                getCarrier(getCarrier(request.getProposalDetails().getCarrierInformation().getCurrentCarrier())));

        request.getProposalDetails().getCarrierInformation().setPreviousCarrierIfLessThan3Years(
                getCarrier(getCarrier(request.getProposalDetails().getCarrierInformation().getPreviousCarrierIfLessThan3Years())));

        if (request.getCurrentQuote().isPresent()) {
            request.getProposalDetails().getCarrierInformation().setCurrentCarrier(
                    request.getCurrentQuote().get().getCarrier());
        }

        var rtqFileUuid = request.getRtqFile() != null
                ? documentStorageService.store(request.getRtqFile())
                : null;

        if (request.getProposalDetails() == null &&
                request.getCustomer().getProposals() != null
                && !request.getCustomer().getProposals().isEmpty()) {
            ProposalDetails details = request.getCustomer().getProposals().getFirst()
                    .getProposalDetailsAsObject();

            request.setProposalDetails(details);
        }

        Proposal proposal = createProposal(request.getCustomer(), user, rtqFileUuid, request.getProposalDetails());

        //if there is a currentQuote start an async process to extract it
        if (request.getCurrentQuote().isPresent()) {
            createPlanWithNoRTQ(proposal, request);
        }

        return proposal;
    }

    private String getCarrier(String carrier) {
        return carrierRepository
                .fuzzyFind(carrier)
                .map(Carrier::getName)
                .orElse(carrier);
    }

    private List<EmployeeClassCreateDTO> buildEmployeeClasses(CreateProposalRequest request) {
        List<String> classNames = request.getCurrentQuote().get().getFiles().stream()
                .map(file -> file.getMetadata().getClassName())
                .filter(className -> !isEmpty(className))
                .distinct()
                .toList();

        return classNames.isEmpty()
                ? List.of(buildEmployeeClass("RTQ", 1))
                : IntStream.range(0, classNames.size())
                .mapToObj(i -> buildEmployeeClass(classNames.get(i), i + 1))
                .toList();
    }

    private EmployeeClassCreateDTO buildEmployeeClass(String name, int order) {
        return EmployeeClassCreateDTO.builder()
                .classDetails(generateEmptyMapInstance("rtqValidation"))
                .name(name)
                .friendly(name)
                .order(order)
                .rtqSetFlag(false)
                .build();
    }

    private Plan createPlanWithNoRTQ(Proposal proposal, CreateProposalRequest request) {
        ParallelUploadResult result =
                documentStorageService.parallelUpload(List.of(request.getCurrentQuote().get()));

        return planService.create(CreatePlanRequest.builder()
                .proposal(proposal)
                .employeeClasses(buildEmployeeClasses(request))
                .name("RTQ")
                .friendly(Optional.of("RTQ"))
                .quotes(result.quotes())
                .extractRtqFromQuote(true)
                .setBackendRtqExtraction(true)
                .detailsConfirmed(false)
                .build());
    }

    public Plan addPlan(AddPlanRequest request) {
        Proposal proposal = findByUuidOrThrow(request.proposalUuid());

        ParallelUploadResult result = documentStorageService.parallelUpload(request.quotes(), request.quoteMetadata());

        return planService.create(CreatePlanRequest.builder()
                .proposal(proposal)
                .employeeClasses(request.employeeClasses())
                .name(request.name())
                .friendly(request.friendly())
                .quotes(result.quotes())
                .detailsConfirmed(true)
                .setBackendRtqExtraction(false)
                .build());
    }

    public Page<Proposal> findAll(Pageable pageable) {
        return repository.findAll(pageable);
    }

    public Mono<Resource> downloadZip(Proposal proposal) {
        return documentStorageService.downloadZip(proposal.getAllDocumentUuids());
    }

    public Proposal update(UUID proposalUuid, UpdateProposalDTO dto) {
        Proposal proposal = repository.findByUuidOrThrow(proposalUuid);
        proposal.setDetailsConfirmed(true);

        proposal.setProposalDetails(dto.getProposalDetails());

        return save(proposal);
    }
}