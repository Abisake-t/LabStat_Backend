package com.scube.bx.backend.features.comparator.customer;

import com.scube.audit.auditable.services.AuditableEntityService;
import com.scube.bx.backend.db.entity.Customer;
import com.scube.bx.backend.db.entity.Plan;
import com.scube.bx.backend.db.entity.Proposal;
import com.scube.bx.backend.db.entity.User;
import com.scube.bx.backend.db.repository.CustomerRepository;
import com.scube.bx.backend.features.comparator.employee_class.EmployeeClassCreateDTO;
import com.scube.bx.backend.features.comparator.plan.CreatePlanRequest;
import com.scube.bx.backend.features.comparator.plan.PlanService;
import com.scube.bx.backend.features.comparator.proposal.CreateProposalRequest;
import com.scube.bx.backend.features.comparator.proposal.ProposalDTO;
import com.scube.bx.backend.features.comparator.proposal.ProposalMapper;
import com.scube.bx.backend.features.comparator.proposal.ProposalService;
import com.scube.bx.backend.features.comparator.rtq.RTQData;
import com.scube.bx.backend.features.comparator.rtq.RTQService;
import com.scube.bx.backend.features.comparator.rtq.SheetData;
import com.scube.bx.backend.features.document_storage.DocumentStorageService;
import com.scube.bx.backend.features.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.IntStream;

import static com.scube.bx.backend.db.util.DbUtil.normalizeSortForNativeQueries;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerService extends AuditableEntityService<Long, Customer, CustomerRepository>{
    private final CustomerMapper customerMapper;
    private final DocumentStorageService documentStorageService;
    private final UserService userService;
    private final PlanService planService;
    private final RTQService rtqService;
    private final ProposalMapper proposalMapper;
    private final ProposalService proposalService;

    public Customer getOrCreateCustomer(CustomerDetails customerDetails) {
        return repository.findByName(customerDetails.getNameOfCompany()).orElseGet(() -> {

            Customer customer = new Customer();
            customer.setName(customerDetails.getNameOfCompany());
            customer.setDetailsFromObject(customerDetails);
            customer.setDetailsConfirmed(true);
            return save(customer);
        });
    }

    public ProposalDTO addProposal(UUID customerUuid, CreateProposalRequest request) {
        User user = userService.getOrCreateUser();
        Customer customer = findByUuidOrThrow(customerUuid);

        if (request.getRtqFile() != null) {
            return createProposalByRTQ(request, user, customer);
        } else {
            return proposalMapper.toProposalDTO(createForExistingCustomer(customerUuid, request));
        }
    }

    private ProposalDTO createProposalByRTQ(CreateProposalRequest request, User user, Customer customer) {
        RTQData rtqData = rtqService.extractRtqData(request.getRtqFile());
        UUID documentUuid = documentStorageService.store(request.getRtqFile());
        Proposal proposal = proposalService.createProposal(user, documentUuid, rtqData.proposalDetails());
        proposal.setDetailsConfirmed(false);
        proposal.setBackendRtqExtraction(true);
        proposal.setSuggestedCarriers(rtqData.suggestedCarriers());
        createPlans(proposal, rtqData.sheetData(), rtqData.rtqMappings());
        customer.addProposal(proposal);
        save(customer);
        var dto = proposalMapper.toProposalDTO(proposal);
        dto.setSuggestedCarriers(rtqData.suggestedCarriers());
        return dto;
    }

    public CustomerDTO createCustomerByRTQ(MultipartFile rtqFile) {
        User user = userService.getOrCreateUser();
        RTQData rtqData = rtqService.extractRtqData(rtqFile);

        UUID documentUuid = documentStorageService.store(rtqFile);

        Customer customer = new Customer();
        customer.setName(rtqData.customerDetails().getNameOfCompany());
        customer.setDetailsFromObject(rtqData.customerDetails());
        customer.setDetailsConfirmed(false);
        customer.setBackendRtqExtraction(true);

        Proposal proposal = proposalService.createProposal(user, documentUuid, rtqData.proposalDetails());
        proposal.setDetailsConfirmed(false);
        proposal.setBackendRtqExtraction(true);
        proposal.setSuggestedCarriers(rtqData.suggestedCarriers());

        createPlans(proposal, rtqData.sheetData(), rtqData.rtqMappings());
        customer.addProposal(proposal);
        var dto = customerMapper.toDTO(save(customer));
        dto.getProposals().forEach(p -> p.setSuggestedCarriers(rtqData.suggestedCarriers()));

        return dto;
    }

    public Customer update(UUID uuid, CustomerDetails customerDetails) {
        Customer customer = findByUuidOrThrow(uuid);
        customer.setName(customerDetails.getNameOfCompany());
        customer.setDetailsFromObject(customerDetails);
        customer.setDetailsConfirmed(true);
        return save(customer);
    }

    public Page<Customer> findAll(Pageable pageable) {
        return repository.findAll(pageable);
    }

    public Page<Customer> findAllWithoutProposals(Pageable pageable) {
        Pageable modifiedPageable = normalizeSortForNativeQueries(pageable);

        return repository.findAllWithoutProposals(modifiedPageable);
    }

    public Proposal createForExistingCustomer(UUID customerUuid, CreateProposalRequest request) {
        Customer customer = findByUuidOrThrow(customerUuid);
        request.setCustomer(customer);

        return proposalService.create(request);
    }

    private List<Plan> createPlans(Proposal proposal, List<SheetData> sheetData, Map<String, Serializable> rtqMappings) {
        List<String> sheetNames = sheetData.stream().map(SheetData::name).toList();

        log.debug("Sheet names: {}", sheetNames);

        List<String> planDetailSheets = sheetNames.stream()
                .filter(sheetName -> sheetName.toUpperCase().startsWith("RTQ")
                        || sheetName.toUpperCase().startsWith("ALT"))
                .toList();

        log.debug("Plan detail sheets: {}", planDetailSheets);

        List<String> plans =  planDetailSheets.stream()
                .map(sheetName -> sheetName.split("-")[0])
                .distinct()
                .toList();

        log.debug("Plans: {}", plans);

        List<String> classes =  planDetailSheets.stream()
                .filter(sheetName -> sheetName.split("-").length > 1)
                .map(sheetName -> sheetName.split("-")[1])
                .distinct()
                .toList();

        log.debug("Classes: {}", classes);

        return createPlans(proposal, sheetData, rtqMappings, plans);
    }

    private List<Plan> createPlans(Proposal proposal, List<SheetData> sheetData, Map<String, Serializable> rtqMappings, List<String> plans) {
        List<Plan> entities = IntStream.range(0, plans.size()).mapToObj(
                i -> {
                    List<SheetData> sheetDataList = sheetData.stream()
                            .filter(sheet -> sheet.name().toUpperCase().startsWith(plans.get(i).toUpperCase()))
                            .toList();
                    return toPlan(proposal, sheetDataList, rtqMappings, i + 1);
                }
        ).toList();

        return entities;
    }

    private Plan toPlan(Proposal proposal, List<SheetData> sheetData,
                               Map<String, Serializable> rtqMappings, int order) {
        List<EmployeeClassCreateDTO> employeeClasses = sheetData.stream()
                .map(sheet -> toEmployeeClass(sheet, rtqMappings, order))
                .toList();

        String planName = sheetData.getFirst().name().split("-")[0];

        var request = CreatePlanRequest.builder()
                .proposal(proposal)
                .employeeClasses(employeeClasses)
                .name(planName)
                .friendly(Optional.of(planName))
                .extractRtqFromQuote(false)
                .detailsConfirmed(false)
                .setBackendRtqExtraction(true)
                .build();

        return planService.createNoQuotes(request, order);
    }


    private static EmployeeClassCreateDTO toEmployeeClass(SheetData sheetData, Map<String, Serializable> rtqMappings, int order) {
        String className = sheetData.name().split("-").length > 1
            ? sheetData.name().split("-")[1]
            : sheetData.name().split("-")[0];

        return EmployeeClassCreateDTO.builder()
                .name(className)
                .friendly(className)
                .classDetails((Map<String, Serializable>)(Map<?,?>) sheetData.data().get("planDetails"))
                .rtqSetFlag(false)
                .order(order)
                .build();
    }
}