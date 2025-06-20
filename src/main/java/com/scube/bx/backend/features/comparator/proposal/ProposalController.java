package com.scube.bx.backend.features.comparator.proposal;

import com.scube.bx.backend.db.entity.Proposal;
import com.scube.bx.backend.features.comparator.plan.PlanDTO;
import com.scube.bx.backend.features.comparator.plan.PlanMapper;
import com.scube.bx.backend.features.comparator.quote.QuoteMetadata;
import com.scube.bx.backend.features.permissions.Permissions;
import com.scube.bx.backend.features.validation.ValidationService;
import com.scube.lib.misc.annotations.validation.NoValidation;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("proposal")
@Slf4j
@Validated
@RequiredArgsConstructor
public class ProposalController {
    private final ProposalService proposalService;
    private final ProposalMapper proposalMapper;
    private final PlanMapper planMapper;
    private final ValidationService validationService;

    @GetMapping("/{proposalUuid}")
    @ResponseStatus(HttpStatus.OK)
    @RolesAllowed(Permissions.Proposal.GET)
    public ProposalDTO get(@PathVariable UUID proposalUuid) {
        return proposalMapper.toProposalDTO(proposalService.findByUuidOrThrow(proposalUuid));
    }

    @GetMapping("v2/{proposalUuid}")
    @ResponseStatus(HttpStatus.OK)
    @RolesAllowed(Permissions.Proposal.GET)
    public ProposalDTOV2 getV2(@PathVariable UUID proposalUuid) {
        return proposalMapper.toProposalDTOV2(proposalService.findByUuidOrThrow(proposalUuid));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE, value="v2/{proposalUuid}/add-plan")
    @ResponseStatus(HttpStatus.OK)
    @SneakyThrows
    @RolesAllowed(Permissions.Proposal.ADD_PLAN)
    public PlanDTO addPlanV2(@PathVariable UUID proposalUuid,
                             @RequestParam MultiValueMap<String, MultipartFile> quotes,
                             @NotEmpty @RequestPart("name") String name,
                             @NoValidation @RequestPart(value="friendly", required = false) Optional<String> friendly,
                             @NotEmpty @RequestPart("rtqClasses") String rtqClasses,
                             @NoValidation @RequestPart(value ="metadata", required = false) String metadataJson) {

        List<QuoteMetadata> quoteMetadata = validationService.validateAndParseQuoteFileMetadata(metadataJson, quotes);

        var employeeClasses = validationService.validateAndParseMultipleRTQs(rtqClasses);

        AddPlanRequest addPlanRequest = AddPlanRequest.builder()
                .proposalUuid(proposalUuid)
                .employeeClasses(employeeClasses)
                .quotes(quotes)
                .quoteMetadata(quoteMetadata)
                .name(name)
                .friendly(friendly)
                .build();

        return planMapper.toPlanDTO(proposalService.addPlan(addPlanRequest));
    }

    @PutMapping(value="{proposalUuid}")
    @ResponseStatus(HttpStatus.OK)
    @SneakyThrows
    @RolesAllowed(Permissions.Proposal.UPDATE)
    public ProposalDTO update(@PathVariable("proposalUuid") @NotNull UUID proposalUuid,
            @RequestPart(required = false) @Valid @RequestBody UpdateProposalDTO dto) {
        return proposalMapper.toProposalDTO(proposalService.update(proposalUuid, dto));
    }

    @DeleteMapping("/{proposalUuid}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @RolesAllowed(Permissions.Proposal.DELETE)
    public void delete(@PathVariable UUID proposalUuid) {
        proposalService.deleteByUuid(proposalUuid);
    }

    @GetMapping("{proposalUuid}/downloadZip")
    @ResponseStatus(HttpStatus.OK)
    @RolesAllowed(Permissions.Proposal.DOWNLOAD_ZIP)
    public Mono<ResponseEntity<Resource>> downloadZip(@PathVariable UUID proposalUuid) {
        Proposal proposal = proposalService.findByUuidOrThrow(proposalUuid);
        Mono<Resource> resource = proposalService.downloadZip(proposal);

        return resource.map(r -> ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("application/zip"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + proposal.zipName() + "\"")
                .body(r));
    }
}