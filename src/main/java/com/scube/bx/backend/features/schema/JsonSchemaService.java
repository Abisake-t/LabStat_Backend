package com.scube.bx.backend.features.schema;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.networknt.schema.ValidationMessage;
import com.scube.audit.auditable.services.AuditableEntityService;
import com.scube.bx.backend.db.entity.JsonSchema;
import com.scube.bx.backend.db.repository.JsonSchemaRepository;
import com.scube.bx.backend.features.validation.exceptions.BadRequestException;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

import static com.scube.bx.backend.features.schema.JsonSchemaUtil.generateEmptyInstance;

@Service
@RequiredArgsConstructor
@Slf4j
public class JsonSchemaService extends AuditableEntityService<Long, JsonSchema, JsonSchemaRepository> {
    private final JsonSchemaFactoryBeanResolver jsonSchemaFactoryBeanResolver;
    private final JsonSchemaMapper jsonSchemaMapper;
    private final ObjectMapper objectMapper;

    public JsonSchema findByNameOrThrow(String jsonSchemaName) {
        return repository.findByNameOrThrow(jsonSchemaName);
    }

    @SneakyThrows
    @Cacheable("dereferencedSchemas")
    public String getDereferencedSchema(String schemaName) {
        JsonSchema schemaEntity = findByNameOrThrow(schemaName);

        return jsonSchemaFactoryBeanResolver.getBean().getDereferencedSchema(schemaEntity.getSchema());
    }

    @Cacheable("schemas")
    private com.networknt.schema.JsonSchema getSchema(String schemaName) {
        JsonSchema schemaEntity = findByNameOrThrow(schemaName);

        return jsonSchemaFactoryBeanResolver.getBean().getSchema(schemaEntity.getSchema());
    }

    @CacheEvict(value = {"schemas, dereferencedSchemas, emptySchemaInstances"}, key = "#schemaName")
    public void cacheEvict(String schemaName) {
        jsonSchemaFactoryBeanResolver.evict();
    }

    @CacheEvict(value = {"schemas, dereferencedSchemas, emptySchemaInstances"})
    public void cacheEvictAll() {
        jsonSchemaFactoryBeanResolver.evict();
    }


    public void validateAndThrow(String schemaName, String jsonData) {
        Set<ValidationMessage> validationResult = validate(schemaName, jsonData);

        if (!validationResult.isEmpty()) {
            String errorMessage = validationResult.stream()
                    .map(ValidationMessage::getMessage)
                    .reduce((msg1, msg2) -> msg1 + "; " + msg2)
                    .orElse("Unknown validation error");

            throw new BadRequestException(errorMessage);
        }
    }

    public Set<ValidationMessage> validate(String schemaName, String jsonData) {
        JsonNode jsonNode =  jsonSchemaMapper.stringToJsonNode(jsonData);
        com.networknt.schema.JsonSchema schema = getSchema(schemaName);

        return schema.validate(jsonNode);
    }

    @CacheEvict(value = {"schemas, dereferencedSchemas, emptySchemaInstances"})
    public JsonSchema put(JsonSchemaDTO jsonSchemaDTO) {
        return repository.findByUuid(jsonSchemaDTO.getUuid())
                .or(() -> repository.findByName(jsonSchemaDTO.getName())) // Check by name if UUID is not found
                .map(existingJsonSchema -> {
                    existingJsonSchema.setName(jsonSchemaDTO.getName());
                    existingJsonSchema.setSchema(jsonSchemaMapper.jsonNodeToString(jsonSchemaDTO.getSchema()));

                    return repository.save(existingJsonSchema);
                })
                .orElseGet(() -> save(jsonSchemaMapper.toEntity(jsonSchemaDTO)));
    }

    public List<JsonSchema> put(List<JsonSchemaDTO> jsonSchemaDTOs) {
        return jsonSchemaDTOs.stream()
                .map(this::put)
                .toList();
    }

    @SneakyThrows
    @Cacheable("emptySchemaInstances")
    public JsonNode getEmptySchemaInstance(String schemaName) {
        String responseSchema = getDereferencedSchema(schemaName);

        JsonNode schemaNode = objectMapper.readTree(responseSchema);
        return generateEmptyInstance(schemaNode);
    }
}
