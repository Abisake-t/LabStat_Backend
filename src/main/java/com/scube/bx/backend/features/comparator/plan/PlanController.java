package com.scube.bx.backend.features.comparator.plan;

import com.scube.bx.backend.features.comparator.quote.QuoteMetadata;
import com.scube.bx.backend.features.permissions.Permissions;
import com.scube.bx.backend.features.validation.ValidationService;
import com.scube.lib.misc.annotations.validation.NoValidation;
import jakarta.annotation.security.RolesAllowed;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.util.MultiValueMap;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static com.scube.bx.backend.features.validation.ComparatorValidationUtil.validateAndParse;

@RestController
@RequestMapping("plan")
@Slf4j
@Validated
@RequiredArgsConstructor
public class PlanController {
    private final PlanService planService;
    private final PlanMapper planMapper;
    private final ValidationService validationService;

    @GetMapping("/{planUuid}")
    @ResponseStatus(HttpStatus.OK)
    @RolesAllowed(Permissions.Plan.GET)
    public PlanDTO get(@PathVariable UUID planUuid) {
        return planMapper.toPlanDTO(planService.findByUuidOrThrow(planUuid));
    }

    @GetMapping("/{planUuid}/status")
    @ResponseStatus(HttpStatus.OK)
    @RolesAllowed(Permissions.Plan.GET)
    public PlanStatusDTO getStatus(@PathVariable UUID planUuid) {
        return planService.getPlanStatus(planUuid);
    }

    @GetMapping("/{planUuid}/get-rtq-diff/{altenatePlanUuid}")
    @ResponseStatus(HttpStatus.OK)
    @RolesAllowed(Permissions.Plan.GET)
    public Object getDiff(@PathVariable UUID planUuid, @PathVariable UUID altenatePlanUuid) {
        return planService.getDiff(planService.findByUuidOrThrow(planUuid).getRtq(),
                planService.findByUuidOrThrow(altenatePlanUuid).getRtq());
    }

    @GetMapping("v2/{planUuid}")
    @ResponseStatus(HttpStatus.OK)
    @RolesAllowed(Permissions.Plan.GET)
    public PlanDTOWithUIFields getV2(@PathVariable UUID planUuid) {
        return planMapper.toPlanDTOWithUIFields(planService.findByUuidOrThrow(planUuid));
    }

    @PatchMapping("v2/{planUuid}")
    @ResponseStatus(HttpStatus.OK)
    @SneakyThrows
    @RolesAllowed(Permissions.Plan.PATCH)
    public PlanDTOWithUIFields patchV2(@PathVariable UUID planUuid,
                                       @RequestParam(required = false) MultiValueMap<String, MultipartFile> quotes,
                                       @NoValidation @RequestPart(value ="metadata", required = false) String metadataJson,
                                       @NoValidation @RequestPart(value="plan", required = false) String plan) {

        List<QuoteMetadata> quoteMetadata = validationService.validateAndParseQuoteFileMetadata(metadataJson, quotes);

        UpdatePlanDTO planDto = validateAndParse(plan, UpdatePlanDTO.class);

        PlanPatchV2Request request = PlanPatchV2Request.builder()
                .planUuid(planUuid)
                .employeeClasses(planDto.getRtqs())
                .quotes(quotes)
                .quoteMetadata(quoteMetadata)
                .name(planDto.getName())
                .friendly(Optional.ofNullable(planDto.getFriendly()))
                .quoteSortOrder(planDto.getQuoteSortOrder())
                .build();

        return planMapper.toPlanDTOWithUIFields(planService.update(planUuid, request));
    }

    @PatchMapping(value = "v2/{planUuid}/quotes")
    @ResponseStatus(HttpStatus.OK)
    @SneakyThrows
    @RolesAllowed(Permissions.Plan.ADD_QUOTES)
    public PlanDTOWithUIFields patchQuotesV2(@PathVariable UUID planUuid, @RequestBody List<UpdatePlanQuoteV2DTO> quotes) {
        return planMapper.toPlanDTOWithUIFields(planService.patchQuotesV2(planUuid, quotes));
    }

    @DeleteMapping("/{planUuid}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @RolesAllowed(Permissions.Plan.DELETE)
    public void delete(@PathVariable UUID planUuid) {
        planService.deleteByUuidForReal(planUuid);
    }

    @GetMapping("{planUuid}/documents")
    @ResponseStatus(HttpStatus.OK)
    @RolesAllowed(Permissions.Plan.GET)
    public Set<UUID> documents(@PathVariable UUID planUuid) {
        return planService.findByUuidOrThrow(planUuid).getAllDocumentUuids();
    }
}