package com.scube.bx.backend.features.inference.prompt;

import com.scube.audit.auditable.services.AuditableEntityService;
import com.scube.bx.backend.db.entity.Prompt;
import com.scube.bx.backend.db.repository.PromptRepository;
import com.scube.bx.backend.features.validation.exceptions.BadRequestException;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;

import static com.scube.bx.backend.features.comparator.util.LoggingUtil.logCurrentMethod;
import static io.micrometer.common.util.StringUtils.isNotEmpty;

@Slf4j
@Service
@RequiredArgsConstructor
public class PromptService  extends AuditableEntityService<Long, Prompt, PromptRepository>  {
    private final PromptMapper promptMapper;

    public Prompt findByNameOrThrow(String promptName) {
        return repository.findByName(promptName).orElseThrow(
                () -> new BadRequestException("Prompt not found: " + promptName)
        );
    }

    public Optional<Prompt> findByName(String promptName) {
        return repository.findByName(promptName);
    }

    public String getPrompt(String promptName) {
        return findByNameOrThrow(promptName).getText();
    }

    @Transactional
    public List<Prompt> importPrompts(List<Prompt> promptList) {
        return promptList.stream()
                .filter(carrier -> !repository.existsByName(carrier.getName()))
                .map(this::save)
                .toList();
    }

    public String buildPrompt(Prompt prompt, Map<String, Object> parameters) {
        logCurrentMethod();

        return buildPrompt(prompt.getText(), parameters);
    }

    public String buildPrompt(String prompt, Map<String, Object> parameters) {
        logCurrentMethod();

        Map<String, Object> processedParams = new HashMap<>();
        for (Map.Entry<String, Object> entry : parameters.entrySet()) {
            Object value = entry.getValue();
            if (value instanceof String stringValue && isNotEmpty(stringValue)) {
                value = validateAndResolvePrompt(stringValue, parameters);
            }
            processedParams.put(entry.getKey(), value);
        }

        return validateAndResolvePrompt(prompt, processedParams);
    }

    private String validateAndResolvePrompt(String template, Map<String, Object> parameters) {
        validateParameters(template, parameters);

        return replacePlaceholders(template, parameters);
    }

    /**
     * Validates that all placeholders in the template are provided in the parameters map.
     *
     * @param template   The template string containing placeholders.
     * @param parameters The map of parameters provided.
     */
    private void validateParameters(String template, Map<String, Object> parameters) {
        Set<String> placeholders = PromptUtils.extractPlaceholders(template);

        StringBuilder missingParams = new StringBuilder();

        for (String placeholder : placeholders) {
            if (!parameters.containsKey(placeholder) || parameters.get(placeholder) == null) {
                if (missingParams.length() > 0) {
                    missingParams.append(", ");
                }
                missingParams.append(placeholder);
            }
        }

        if (missingParams.length() > 0) {
            throw new IllegalArgumentException("Missing required parameters: " + missingParams);
        }
    }

    /**
     * Replaces placeholders in the template with corresponding values from the parameters map.
     *
     * @param template   The template string containing placeholders.
     * @param parameters The map of parameters provided.
     * @return The rendered prompt string with placeholders replaced.
     */
    private String replacePlaceholders(String template, Map<String, Object> parameters) {
        String rendered = template;
        for (Map.Entry<String, Object> entry : parameters.entrySet()) {
            String placeholder = String.format("{%s}", entry.getKey());
            String value = entry.getValue() != null ? entry.getValue().toString() : "";
            rendered = rendered.replace(placeholder, value);
        }
        return rendered;
    }

    public Prompt update(@Valid PromptDTO request) {
        logCurrentMethod();

        if (request.getUuid() == null) {
            throw new BadRequestException("UUID is required for update");
        }

        Prompt prompt = findByUuidOrThrow(request.getUuid());

        promptMapper.update(prompt, request);

        return save(prompt);
    }

    public Prompt put(PromptDTO dto) {
        return repository.findByUuid(dto.getUuid())
                .or(() -> repository.findByName(dto.getName()))
                .map(existing -> {
                    promptMapper.update(existing, dto);
                    return save(existing);
                })
                .orElseGet(() -> repository.save(promptMapper.toPrompt(dto)));
    }

    public List<Prompt> put(List<PromptDTO> prompts) {
        return prompts.stream()
                .map(this::put)
                .toList();
    }
}