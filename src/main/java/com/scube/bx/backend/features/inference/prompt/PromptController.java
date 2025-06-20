package com.scube.bx.backend.features.inference.prompt;

import com.scube.bx.backend.features.permissions.Permissions;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("prompt")
@Slf4j
@Validated
@RequiredArgsConstructor
public class PromptController {
    private final PromptService promptService;
    private final PromptMapper promptMapper;

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    @RolesAllowed(Permissions.Prompt.EXPORT_PROMPTS)
    public List<PromptDTO> exportPrompts() {
        return promptMapper.toPromptDTOList(promptService.findAll());
    }

    @GetMapping("/{promptUuid}")
    @RolesAllowed(Permissions.Prompt.GET_BY_UUID)
    public PromptDTO getByUuid(@PathVariable UUID promptUuid) {
        return promptMapper.toPromptDTO(promptService.findByUuidOrThrow(promptUuid));
    }

    @GetMapping("/{promptName}/name")
    @RolesAllowed(Permissions.Prompt.GET_BY_NAME)
    public PromptDTO getByName(@NotEmpty @PathVariable String promptName) {
        return promptMapper.toPromptDTO(promptService.findByNameOrThrow(promptName));
    }

    @PostMapping
    @RolesAllowed(Permissions.Prompt.CREATE)
    public PromptDTO create(@Valid @RequestBody CreatePromptRequest request) {
        return promptMapper.toPromptDTO(promptService.save(promptMapper.toPrompt(request)));
    }

    @PutMapping
    @RolesAllowed(Permissions.Prompt.UPDATE)
    public PromptDTO update(@Valid @RequestBody PromptDTO request) {
        return promptMapper.toPromptDTO(promptService.update(request));
    }

    @PostMapping("import")
    @RolesAllowed(Permissions.Prompt.IMPORT_PROMPT)
    public List<PromptDTO> importPrompt(@Valid @RequestBody List<CreatePromptRequest> request) {
        return promptMapper.toPromptDTOList(promptService.importPrompts(promptMapper.toPromptListFromCreatePromptRequest(request)));
    }

//    @DeleteMapping("/{promptUuid}")
//    @RolesAllowed(Permissions.Prompt.DELETE)
//    public void delete(@PathVariable UUID promptUuid) {
//        promptService.deleteByUuid(promptUuid);
//    }
}