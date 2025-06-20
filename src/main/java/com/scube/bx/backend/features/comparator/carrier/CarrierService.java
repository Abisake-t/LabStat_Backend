package com.scube.bx.backend.features.comparator.carrier;

import com.scube.audit.auditable.services.AuditableEntityService;
import com.scube.bx.backend.db.entity.Carrier;
import com.scube.bx.backend.db.entity.Prompt;
import com.scube.bx.backend.db.repository.CarrierRepository;
import com.scube.bx.backend.features.inference.prompt.PromptService;
import com.scube.bx.backend.features.schema.JsonSchemaService;
import com.scube.bx.backend.features.validation.exceptions.BadRequestException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Objects;

import static io.micrometer.common.util.StringUtils.isEmpty;

@Slf4j
@Service
@RequiredArgsConstructor
public class CarrierService  extends AuditableEntityService<Long, Carrier, CarrierRepository>  {
    private final PromptService promptService;
    private final CarrierMapper carrierMapper;
    private final JsonSchemaService jsonSchemaService;

    public Carrier findByNameOrThrow(String name) {
        return repository.findByNameOrThrow(name);
    }

    @Transactional
    public List<Carrier> importCarriers(List<Carrier> carriers) {
        return carriers.stream()
                .filter(carrier -> !repository.existsByName(carrier.getName()))
                .map(this::save)
                .toList();
    }

    public Carrier put(UpdateCarrierDTO dto) {
        validate(dto);

        var carrier = repository.findByUuid(dto.getUuid())
                .or(() -> repository.findByName(dto.getName()))
                .map(c -> {
                    if (isNotEmpty(dto.getDescription())) {
                        c.setDescription(dto.getDescription());
                    }

                    if (isNotEmpty(dto.getName())) {
                        c.setName(dto.getName());
                    }

                    if (dto.getDefaultValues() != null) {
                        c.setDefaultValues(dto.getDefaultValues());
                    }

                    return c;
                })
                .orElseGet(() -> {
                    if (isEmpty(dto.getName())) {
                        throw new BadRequestException("Name is required for insert");
                    }

                    if (isEmpty(dto.getDescription())) {
                        throw new BadRequestException("Description is required for insert");
                    }
                    return carrierMapper.toCarrier(dto);
                });

        addPrompts(dto, carrier);

        return save(carrier);
    }

    public List<Carrier> put(List<UpdateCarrierDTO> carriers) {
        return carriers.stream()
                .map(this::put)
                .toList();
    }

    public Carrier create(CreateCarrierDTO dto) {
        Carrier carrier = carrierMapper.toCarrier(dto);

        validate(dto);

        addPrompts(dto, carrier);

        return save(carrier);
    }

    private void addPrompts(ICarrierDTO dto, Carrier carrier) {
        if (isNotEmpty(dto.getPrompts())) {
            dto.getPrompts().forEach((prompt) ->
                    promptService.findByName(prompt.getName())
                            .ifPresentOrElse(
                                    existingPrompt -> {
                                        existingPrompt.setText(prompt.getText());
                                        existingPrompt.setType(prompt.getType());
                                        promptService.save(existingPrompt);
                                    },
                                    () -> carrier.getPrompts().add(
                                            Prompt.builder()
                                                    .name(prompt.getName())
                                                    .text(prompt.getText())
                                                    .type(prompt.getType())
                                                    .build()
                                    )
                            )
            );
        }

        if (isNotEmpty(dto.getPromptUuids())) {
            dto.getPromptUuids().stream()
                    .map(promptService::findByUuidOrThrow)
                    .filter(prompt -> !carrier.getPrompts().contains(prompt))
                    .forEach(carrier.getPrompts()::add);
        }


        if (isNotEmpty(dto.getPromptNames())) {
            dto.getPromptNames().stream()
                    .map(promptService::findByNameOrThrow)
                    .filter(prompt -> !carrier.getPrompts().contains(prompt))
                    .forEach(carrier.getPrompts()::add);
        }
    }

    private void validate(ICarrierDTO dto) {
        boolean hasPromptMap = isNotEmpty(dto.getPrompts());
        boolean hasPrompts = isNotEmpty(dto.getPromptUuids());
        boolean hasPromptNames = isNotEmpty(dto.getPromptNames());

        if ((hasPromptMap && (hasPrompts || hasPromptNames)) || (hasPrompts && hasPromptNames)) {
            throw new BadRequestException("Only one of promptMap, prompts, or promptNames can be provided");
        }
    }

    private boolean isNotEmpty(String str) {
        return str != null && !str.isEmpty();
    }

    private boolean isNotEmpty(Collection collection) {
        return collection != null && !collection.isEmpty();
    }

    public List<CarrierDTONoPrompts> getSuggestedCarriers(Collection<String> carriers) {
        return carriers
                .stream()
                .filter(Objects::nonNull)
                .map(carrier -> carrierMapper.toCarrierDTONoPrompts(repository.fuzzyFind(carrier).orElse(null)))
                .filter(Objects::nonNull)
                .toList();
    }
}