package com.scube.bx.backend.features.schema;

import com.fasterxml.jackson.databind.JsonNode;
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

import static com.scube.bx.backend.features.schema.JsonSchemaUtil.generateEmptyInstance;

@RestController
@RequestMapping("json-schema")
@Slf4j
@Validated
@RequiredArgsConstructor
public class JsonSchemaController {
    private final JsonSchemaService jsonSchemaService;
    private final JsonSchemaMapper jsonSchemaMapper;

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    @RolesAllowed(Permissions.JsonSchema.GET_ALL)
    public List<JsonSchemaDTO> getAll() {
        return jsonSchemaMapper.toDTO(jsonSchemaService.findAll());
    }

    @GetMapping("/{jsonSchemaUuid}")
    @ResponseStatus(HttpStatus.OK)
    @RolesAllowed(Permissions.JsonSchema.GET_BY_UUID)
    public JsonSchemaDTO getByUuid(@PathVariable UUID jsonSchemaUuid) {
        return jsonSchemaMapper.toDTO(jsonSchemaService.findByUuidOrThrow(jsonSchemaUuid));
    }

    @GetMapping("/name/{jsonSchemaName}")
    @ResponseStatus(HttpStatus.OK)
    @RolesAllowed(Permissions.JsonSchema.GET_BY_NAME)
    public JsonSchemaDTO getByName(@PathVariable @NotEmpty String jsonSchemaName) {
        return jsonSchemaMapper.toDTO(jsonSchemaService.findByNameOrThrow(jsonSchemaName));
    }

    @GetMapping("/name/{jsonSchemaName}/instance")
    @ResponseStatus(HttpStatus.OK)
    @RolesAllowed(Permissions.JsonSchema.GET_INSTANCE_BY_NAME)
    public JsonNode getInstanceByName(@PathVariable @NotEmpty String jsonSchemaName) {
        return generateEmptyInstance(jsonSchemaName);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @RolesAllowed(Permissions.JsonSchema.CREATE)
    public JsonSchemaDTO create(@Valid @RequestBody JsonSchemaDTO jsonSchemaDTO) {
        return jsonSchemaMapper.toDTO(jsonSchemaService.save(jsonSchemaMapper.toEntity(jsonSchemaDTO)));
    }

    @PutMapping
    @ResponseStatus(HttpStatus.CREATED)
    @RolesAllowed(Permissions.JsonSchema.PUT)
    public JsonSchemaDTO put(@Valid @RequestBody JsonSchemaDTO jsonSchemaDTO) {
        return jsonSchemaMapper.toDTO(jsonSchemaService.put(jsonSchemaDTO));
    }

    @DeleteMapping("/cache/clear")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @RolesAllowed(Permissions.JsonSchema.CLEAR_ALL_CACHES)
    public void clearAllCaches() {
        jsonSchemaService.cacheEvictAll();
    }

    @DeleteMapping("/{jsonSchemaUuid}")
    @RolesAllowed(Permissions.JsonSchema.DELETE)
    public void delete(@PathVariable UUID jsonSchemaUuid) {
        jsonSchemaService.deleteByUuid(jsonSchemaUuid);
    }
}