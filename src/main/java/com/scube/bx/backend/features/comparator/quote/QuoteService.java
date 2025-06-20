package com.scube.bx.backend.features.comparator.quote;

import com.scube.audit.auditable.services.AuditableEntityService;
import com.scube.bx.backend.db.entity.*;
import com.scube.bx.backend.db.repository.QuoteRepository;
import com.scube.bx.backend.features.comparator.carrier.CarrierService;
import com.scube.bx.backend.features.comparator.employee_class.EmployeeClassQuotePatchDTO;
import com.scube.bx.backend.features.comparator.plan.PlanStatusDTO;
import com.scube.bx.backend.features.comparator.plan.UpdatePlanQuoteV2DTO;
import com.scube.bx.backend.features.validation.exceptions.NotFoundException;
import com.scube.rabbit.core.AmqpGateway;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static com.scube.bx.backend.features.comparator.quote.JsonUtils.merge;
import static com.scube.bx.backend.features.comparator.util.LoggingUtil.logCurrentMethod;
import static com.scube.bx.backend.features.schema.JsonSchemaUtil.generateEmptyMapInstance;
import static com.scube.bx.backend.features.ui.UIService.unwrapUiFields;

@Slf4j
@Service
@RequiredArgsConstructor
public class QuoteService extends AuditableEntityService<Long, Quote, QuoteRepository> {
    private final CarrierService carrierService;
    private final AmqpGateway amqpGateway;

    public List<PlanStatusDTO.QuoteProjection> findAllByPlanId(Long planId) {
        return repository.findQuotesByPlanId(planId);
    }

    public void completeOcr(Quote quote) {
        logCurrentMethod();

        if (quote.anyDocumentOcrFailed()) {
            quote.setStatus(Quote.Status.OCR_FAILED);
            quote.setOcrCompleteTs(Instant.now());
            save(quote);
            log.info("Quote OCR failed, {}", quote.getUuid());
        } else {
            quote.setStatus(Quote.Status.OCR_COMPLETE);
            quote = save(quote);
            quote.setOcrCompleteTs(Instant.now());
            log.info("Quote OCR complete, {}", quote.getUuid());
            amqpGateway.publish(new QuoteOcrCompleteEvent(quote.getUuid()));
        }
    }

    public void updateEmployeeClassQuoteDetails(UpdatePlanQuoteV2DTO dto, Quote quote) {
        for (EmployeeClassQuotePatchDTO patchedClass : dto.getEmployeeClasses()) {
            patchEmployeeClassV2(patchedClass, quote);
        }
    }

    private void patchEmployeeClassV2(EmployeeClassQuotePatchDTO patchedClass, Quote quote) {
        EmployeeClassQuote ecq = quote.getEmployeeClassQuotes()
                .stream()
                .filter(ecqMatch -> ecqMatch.getUuid().equals(patchedClass.getUuid()))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Employee class not found for quote"));

        if (!patchedClass.getQuoteDetails().isEmpty()) {
            Map<String,Serializable> patched = merge(ecq.getFormattedQuoteDetails(), unwrapUiFields(patchedClass.getQuoteDetails()));

            ecq.setFormattedQuoteDetails(patched);
        }
    }

    public List<Quote> putQuotes(Plan plan, List<CreateQuoteDTO> dtos) {
        return dtos.stream().map(dto -> putQuote(plan, dto)).toList();
    }

    public Quote putQuote(Plan plan, CreateQuoteDTO dto) {
        Optional<Quote> existingQuote = plan.getQuoteByCarrier(dto.getCarrier());
        if (existingQuote.isPresent()) {
            return updateQuote(existingQuote.get(), dto);
        } else {
            return createQuote(dto);
        }
    }

    private Quote updateQuote(Quote quote, CreateQuoteDTO dto) {
        quote.setQuoteType(dto.getQuoteType());
        quote.addDocuments(dto.getFiles().stream().map(QuoteDocument::new).toList());
        return quote;
    }

    public List<Quote> createQuotes(List<CreateQuoteDTO> dtos) {
        return dtos.stream().map(this::createQuote).toList();
    }

    public Quote createQuote(CreateQuoteDTO dto) {
        Carrier carrier = carrierService.findByNameOrThrow(dto.getCarrier());
        Quote quote = new Quote();
        quote.setStatus(Quote.Status.ACCEPTED);
        quote.setCarrier(carrier);
        quote.addDocuments(dto.getFiles().stream().map(QuoteDocument::new).toList());
        quote.setQuoteType(dto.getQuoteType());
        return quote;
    }

    public void retryDataExtractionInference(UUID quoteUuid, QuoteRetryInferenceRequest request) {
        //todo check if the status is OCR_STARTED, if so try completing it
        //and if that fails restart the OCR
        if(existsByUuid(quoteUuid)) {
            amqpGateway.publish(new RetryQuoteInferenceCommand(quoteUuid, null));
        } else {
            throw new NotFoundException("Quote not found.");
        }
    }

    public static Map<String, Serializable> emptyResponseSchema() {
        return generateEmptyMapInstance("plan");
    }

    @Transactional
    public void deleteByUuidForReal(UUID uuid) {
        Optional<Quote> optional = findByUuid(uuid);
        if (optional.isPresent()) {
            Quote q = optional.get();
            Plan plan = q.getPlan();
            if (plan != null) {
                plan.getQuotes().remove(q);
            }

            delete(q);
        }
    }
}