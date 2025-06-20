package com.scube.bx.backend.features.comparator.quote;

import com.scube.bx.backend.db.entity.Plan;
import com.scube.bx.backend.features.permissions.Permissions;
import com.scube.multi.tenant.annotations.BypassArchUnitAsyncTest;
import jakarta.annotation.security.RolesAllowed;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("quote")
@Slf4j
@Validated
@RequiredArgsConstructor
public class QuoteController {
    private final QuoteService quoteService;
    private final QuoteMapper quoteMapper;

    @GetMapping("/v2/{quoteUuid}")
    @ResponseStatus(HttpStatus.OK)
    @RolesAllowed(Permissions.Quote.GET)
    public QuoteDTOWithUIFields getV2(@PathVariable UUID quoteUuid) {
        return quoteMapper.toQuoteDTOWithUIFields(quoteService.findByUuidOrThrow(quoteUuid));
    }

    @GetMapping("/sort/types")
    @ResponseStatus(HttpStatus.OK)
    @RolesAllowed(Permissions.Quote.GET)
    public List<Plan.QuoteSortOrder> getV2() {
        return Arrays.stream(Plan.QuoteSortOrder.values()).toList();
    }

    @GetMapping("/{quoteUuid}/retry")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @RolesAllowed(Permissions.Quote.RETRY)
    @BypassArchUnitAsyncTest
    public ResponseEntity<Void> retry(@PathVariable UUID quoteUuid, @RequestBody(required = false) QuoteRetryInferenceRequest dto) {
        quoteService.retryDataExtractionInference(quoteUuid, dto);

        return ResponseEntity.accepted().build();
    }

    @DeleteMapping("/{quoteUuid}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @RolesAllowed(Permissions.Quote.DELETE)
    public void delete(@PathVariable UUID quoteUuid) {
        quoteService.deleteByUuidForReal(quoteUuid);
    }
}