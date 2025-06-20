package com.scube.bx.backend.features.ui;

import com.scube.bx.backend.features.permissions.Permissions;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("ui")
@Slf4j
@Validated
@RequiredArgsConstructor
public class UIController {
    private final UIService uiService;
    private final UIMapper uiMapper;

    @GetMapping
    @RolesAllowed(Permissions.UI.GET_ALL)
    @ResponseStatus(HttpStatus.OK)
    public List<UIFieldDTO> getAll() {
        return uiMapper.toDTO(uiService.findAll());
    }

    @GetMapping("/{uiFieldUuid}")
    @RolesAllowed(Permissions.UI.GET_BY_UUID)
    @ResponseStatus(HttpStatus.OK)
    public UIFieldDTO getByUuid(@PathVariable UUID uiFieldUuid) {
        return uiMapper.toDTO(uiService.findByUuidOrThrow(uiFieldUuid));
    }

    @GetMapping("/{uiFieldName}/name")
    @RolesAllowed(Permissions.UI.GET_BY_NAME)
    @ResponseStatus(HttpStatus.OK)
    public UIFieldDTO getByName(@PathVariable @NotEmpty String uiFieldName) {
        return uiMapper.toDTO(uiService.findByNameOrThrow(uiFieldName));
    }

    @PutMapping
    @RolesAllowed(Permissions.UI.PUT)
    @ResponseStatus(HttpStatus.CREATED)
    public List<UIFieldDTO> put(@Valid @RequestBody UIFieldDTO... uiFieldDTOs) {
        return uiMapper.toDTO(uiService.put(Arrays.stream(uiFieldDTOs).toList()));
    }

    @DeleteMapping("/cache/clear")
    @RolesAllowed(Permissions.UI.CLEAR_ALL_CACHES)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void clearAllCaches() {
        uiService.cacheEvictAll();
    }

    @DeleteMapping("/{uiFieldUuid}")
    @RolesAllowed(Permissions.UI.DELETE)
    public void delete(@PathVariable UUID uiFieldUuid) {
        uiService.deleteByUuid(uiFieldUuid);
    }
}
