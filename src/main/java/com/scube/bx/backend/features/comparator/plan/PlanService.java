package com.scube.bx.backend.features.comparator.plan;

import com.scube.audit.auditable.services.AuditableEntityService;
import com.scube.bx.backend.db.entity.*;
import com.scube.bx.backend.db.repository.PlanRepository;
import com.scube.bx.backend.features.comparator.employee_class.*;
import com.scube.bx.backend.features.comparator.quote.QuoteMapper;
import com.scube.bx.backend.features.comparator.quote.QuoteService;
import com.scube.bx.backend.features.document_storage.DocumentStorageService;
import com.scube.bx.backend.features.document_storage.ParallelUploadResult;
import com.scube.bx.backend.features.validation.exceptions.BadRequestException;
import com.scube.document.dto.gen_dto.DocumentDto;
import com.scube.rabbit.core.AmqpGateway;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.MultiValueMap;
import org.springframework.vault.support.JsonMapFlattener;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Mono;

import java.io.Serializable;
import java.util.*;
import java.util.stream.Collectors;

import static com.scube.bx.backend.features.comparator.util.FileHashUtil.computeMD5Hash;
import static io.micrometer.common.util.StringUtils.isEmpty;
import static io.micrometer.common.util.StringUtils.isNotEmpty;

@Slf4j
@Service
@RequiredArgsConstructor
public class PlanService extends AuditableEntityService<Long, Plan, PlanRepository> {
    private final QuoteService quoteService;
    private final QuoteMapper quoteMapper;
    private final DocumentStorageService documentStorageService;
    private final AmqpGateway amqpGateway;
    private final EmployeeClassMapper employeeClassMapper;
    private final PlanMapper planMapper;
    private final EmployeeClassQuoteService employeeClassQuoteService;

    public PlanStatusDTO getPlanStatus(UUID planUuid) {
        PlanStatusDTO.PlanProjection planProjection = repository.findByUuidAndFetchMinimal(planUuid).orElseThrow();
        List<PlanStatusDTO.QuoteProjection> quotes = quoteService.findAllByPlanId(planProjection.getId());
        return planMapper.toPlanStatusDTO(planProjection, quotes);
    }

    public Plan update(UUID planUuid, PlanPatchV2Request request) {
        final Plan plan = findByUuidOrThrow(planUuid);

        if (request.quotes() != null && !request.quotes().isEmpty()) {
            removeDuplicates(request.quotes(), plan);

            ParallelUploadResult result =
                    documentStorageService.parallelUpload(request.quotes(), request.quoteMetadata());

            plan.addAllQuotes(quoteService.putQuotes(plan, result.quotes()));

            updateCustomerCurrentCarrier(result, plan);
        }

        if (request.friendly().isPresent()) {
            plan.setFriendly(request.friendly().get());
        }
        if (isNotEmpty(request.name())) {
            plan.setName(request.name());
        }

        List<EmployeeClassPatchDTO> newEmpClasses = new ArrayList<>();

        if (request.employeeClasses() != null && !request.employeeClasses().isEmpty()) {
            var updatedEmpClasses = request.employeeClasses().stream()
                    .filter(ec -> ec.getUuid() != null)
                    .toList();

            log.debug("Updated Classes: {} ", updatedEmpClasses.stream()
                    .map(EmployeeClassPatchDTO::getName)
                    .collect(Collectors.joining(", ")));

            updatedEmpClasses.forEach(ec -> updateEmployeeClass(ec, plan));

            newEmpClasses = request.employeeClasses().stream()
                    .filter(ec -> ec.getUuid() == null)
                    .toList();

            log.debug("New Classes: {} ", newEmpClasses.stream()
                    .map(EmployeeClassPatchDTO::getName)
                    .collect(Collectors.joining(", ")));

            newEmpClasses.forEach(ec -> {
                EmployeeClass ecEntity = employeeClassMapper.toEntityFromPatchDTO(ec);
                plan.addClass(ecEntity);
            });

            //determine class display order and differences
            setClassDifferencesAndOrder(plan);
            plan.setDetailsConfirmed(true);
        }

        employeeClassQuoteService.createEmployeeClassQuotes(plan);

        Plan updatedPlan = save(plan);

        amqpGateway.publish(new PlanUpdatedEvent(updatedPlan.getUuid(),
                newEmpClasses.stream().map(ec -> ec.getUuid()).toList()));

        return updatedPlan;
    }

    private static void updateCustomerCurrentCarrier(ParallelUploadResult result, Plan plan) {
        var currentQuotes = result.quotes().stream()
                .filter(q -> q.getQuoteType().equals(Quote.Type.CURRENT))
                .toList();

        if (currentQuotes.size() > 0) {
            plan.getProposal().getCustomer()
                    .getDetails().put("currentCarrier", currentQuotes.get(0).getCarrier());
        }
    }

    private static void setClassDifferencesAndOrder(Plan plan) {
        var firstClass = plan.getEmployeeClasses().getFirst();
        firstClass.setDisplayOrder(1);

        if (plan.getEmployeeClasses().size() > 1) {
            List<EmployeeClass> employeeClasses = plan.getEmployeeClasses();

            for (int i = 0; i < employeeClasses.size(); i++) {
                EmployeeClass ec = employeeClasses.get(i);

                ec.setClassFields(ec.calculateClassDifferences());
                ec.setDisplayOrder(i + 1);
            }
        }
    }

    private static void updateEmployeeClass(EmployeeClassPatchDTO ec, Plan plan) {
        EmployeeClass employeeClass =
                plan.getEmployeeClasses().stream()
                        .filter(c -> c.getUuid().equals(ec.getUuid()))
                        .findFirst()
                        .orElseThrow(() -> new BadRequestException("Employee class not found: " + ec.getUuid()));

        //update existing
        employeeClass.setName(ec.getName());
        employeeClass.setFriendly(ec.getFriendly());
        employeeClass.setDisplayOrder(ec.getOrder());
        employeeClass.setRtqFromObject(ec.getClassDetails());
        employeeClass.setRtqSetFlag(true);
    }

    private void removeDuplicates(MultiValueMap<String, MultipartFile> quoteFiles, Plan plan) {
        List<Quote> existingQuotesWithMatchingCarriers = plan.getQuotes().stream()
                .filter(q -> quoteFiles.keySet().contains(q.getCarrier().getName())).toList();

        for (Quote match : existingQuotesWithMatchingCarriers) {
            removeDuplicates(quoteFiles.get(match.getCarrier().getName()), match);
        }
    }

    private void removeDuplicates(List<MultipartFile> newFiles, Quote match) {
        List<String> existingHashes = documentStorageService.fetchMetadata(
                        match.getDocuments().stream()
                                .map(QuoteDocument::getDocumentStorageUuid)
                                .toList()
                ).stream()
                .map(DocumentDto::getMd5Hash)
                .toList();

        newFiles.removeIf(file -> {
            String md5Hash = computeMD5Hash(file);
            boolean isDuplicate = isNotEmpty(md5Hash) && existingHashes.contains(md5Hash);
            if (isDuplicate) {
                log.warn("Removing duplicate file from request:\ncarrier: {}\nfileName: {}",
                        match.getCarrier().getName(), file.getOriginalFilename());
            }
            return isDuplicate;
        });
    }

    @Transactional
    public void deleteByUuidForReal(UUID uuid) {
        Optional<Plan> optional = findByUuid(uuid);
        if (optional.isPresent()) {
            Plan plan = optional.get();
            Proposal proposal = plan.getProposal();
            if (proposal != null) {
                proposal.getPlans().remove(plan);
            }

            delete(plan);
        }
    }

    public Plan create(CreatePlanRequest request) {
        Plan plan = new Plan();
        plan.addAllQuotes(quoteService.createQuotes(request.quotes()));
        plan.setName(request.name());
        plan.setFriendly(request.friendly().isPresent() ? request.friendly().get() : request.name());
        plan.setDetailsConfirmed(request.detailsConfirmed());
        plan.setBackendRtqExtraction(request.setBackendRtqExtraction());

        request.employeeClasses()
                .stream().forEach(ec -> {
                    if (ec.getRtqSetFlag() == null) {
                        ec.setRtqSetFlag(true);
                    }
                });

        plan.addClasses(employeeClassMapper.toEmployeeClassEntity(request.employeeClasses()));
        plan.setRtqFromObject(plan.getEmployeeClasses().getFirst().getRtq());
        plan.setExtractRtqFromQuote(request.extractRtqFromQuote());

        employeeClassQuoteService.createEmployeeClassQuotes(plan);

        //determine class display order and differences
        setClassDifferencesAndOrder(plan);

        //Determine plan order and differences
        if (request.name().equalsIgnoreCase("RTQ")) {
            plan.setRtqNumber(1);
        } else if (request.proposal().getPlans().isEmpty()) {
            plan.setRtqNumber(1);
            plan.setName("RTQ");
        } else {
            int maxRtqNumber = request.proposal().getPlans()
                    .stream()
                    .mapToInt(Plan::getRtqNumber)
                    .max()
                    .orElse(1);

            Plan mainPlan = request.proposal().getPlans().stream().filter(p -> p.isMain()).findFirst().orElseThrow();

            plan.setRtqNumber(maxRtqNumber + 1);
            plan.setAlternateFields(getDiff(mainPlan.getRtq(), plan.getRtq()));
        }
        request.proposal().addPlans(List.of(plan));
        plan = save(plan);

        amqpGateway.publish(new PlanCreatedEvent(plan.getUuid()));

        return plan;
    }

    public static Map<String, Object> getDiff(Map<String, Serializable> main, Map<String, Serializable> alternate) {
        Map<String, Object> mainFields = JsonMapFlattener.flatten(main);
        Map<String, Object> alternateFields = JsonMapFlattener.flatten(alternate);

        Map<String, Object> differences = new HashMap<>();

        // Check keys in alternateFields - find added or changed fields
        for (Map.Entry<String, Object> entry : alternateFields.entrySet()) {
            String key = entry.getKey();
            Object altVal = entry.getValue();
            Object mainVal = mainFields.get(key);

            if (mainVal == null) {
                // Key doesn't exist in main, so it's newly added
                differences.put(key, altVal);
            } else if (!valuesAreEqual(mainVal, altVal)) {
                // Key exists in both but values differ
                differences.put(key, altVal);
            }
        }

        // Check for keys that are missing in alternateFields but present in mainFields
        for (String key : mainFields.keySet()) {
            if (!alternateFields.containsKey(key)) {
                // Key was removed in alternate
                differences.put(key, null);
            }
        }

        return differences;
    }

    private static boolean valuesAreEqual(Object val1, Object val2) {
        if (val1 == val2) {
            return true;
        }
        if (val1 == null || val2 == null) {
            return false;
        }
        return val1.equals(val2);
    }

    public Plan addClasses(UUID planUuid, List<EmployeeClassCreateDTO> classes) {
        Plan plan = findByUuidOrThrow(planUuid);
        plan.addClasses(employeeClassMapper.toEmployeeClassEntity(classes));

        amqpGateway.publish(new EmployeeClassCreatedEvent(plan.getUuid()));

        return plan;
    }

    @Transactional
    public Plan patchQuotesV2(UUID planUuid, List<UpdatePlanQuoteV2DTO> quotes) {
        Plan plan = findByUuidOrThrow(planUuid);

        for (UpdatePlanQuoteV2DTO dto : quotes) {
            Quote quote = retrieveQuote(dto, plan);

            if (dto.getEmployeeClasses() != null && !dto.getEmployeeClasses().isEmpty()) {
                quoteService.updateEmployeeClassQuoteDetails(dto, quote);
            }
        }

        return save(plan);
    }

    private static Quote retrieveQuote(UpdatePlanQuoteV2DTO dto, Plan plan) {
        if (dto.getUuid() == null && isEmpty(dto.getCarrier())) {
            throw new BadRequestException("One is required, Carrier or UUID");
        } else if (dto.getUuid() != null) {
            return plan.getQuoteByUUID(dto.getUuid())
                    .orElseThrow(() -> new BadRequestException("Quote not found for plan"));
        } else {
            return plan.getQuoteByCarrier(dto.getCarrier())
                    .orElseThrow(() -> new BadRequestException("Quote not found for plan"));
        }
    }

    public Mono<Resource> downloadZip(Plan plan) {
        Set<UUID> planQuoteUuids = plan.getQuoteDocumentUuids();
        planQuoteUuids.add(plan.getProposal().getRtqFileUuid());
        return documentStorageService.downloadZip(planQuoteUuids);
    }

    public Plan createNoQuotes(CreatePlanRequest request, int planNumber) {
        Plan plan = new Plan();
        plan.setName(request.name());
        plan.setFriendly(request.friendly().isPresent() ? request.friendly().get() : request.name());

        request.employeeClasses()
                .stream().forEach(ec -> {
                    if (ec.getRtqSetFlag() == null) {
                        ec.setRtqSetFlag(true);
                    }
                });

        plan.addClasses(employeeClassMapper.toEmployeeClassEntity(request.employeeClasses()));
        plan.setRtqFromObject(plan.getEmployeeClasses().getFirst().getRtq());
        plan.setExtractRtqFromQuote(request.extractRtqFromQuote());
        plan.setBackendRtqExtraction(true);
        plan.setDetailsConfirmed(false);

        //determine class display order and differences
        setClassDifferencesAndOrder(plan);

        //Determine plan order and differences
        if (planNumber == 1) {
            plan.setRtqNumber(1);
            plan.setName("RTQ");
        } else {
            Plan rtqPlan = request.proposal().getPlans().stream().filter(Plan::isMain).findFirst().orElseThrow();

            plan.setRtqNumber(planNumber);
            plan.setAlternateFields(getDiff(rtqPlan.getRtq(), plan.getRtq()));
        }

        request.proposal().addPlan(plan);

        return plan;
    }
}