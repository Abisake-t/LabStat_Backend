package com.scube.bx.backend.features.schema;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.scube.bx.backend.db.entity.JsonSchema;
import com.scube.bx.backend.db.mapper.IgnoreAuditableFields;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;

@Mapper(componentModel = "spring")
public interface JsonSchemaMapper {
    @Mapping(source = "schema", target = "schema", qualifiedByName = "stringToJsonNode")
    JsonSchemaDTO toDTO(JsonSchema jsonSchema);
    List<JsonSchemaDTO> toDTO(List<JsonSchema> jsonSchemas);

    @IgnoreAuditableFields
    @Mapping(source = "schema", target = "schema", qualifiedByName = "jsonNodeToString")
    @Mapping(target = "propertiesNoValidation", ignore = true)
    JsonSchema toEntity(JsonSchemaDTO jsonSchemaDTO);
    List<JsonSchema> toEntity(List<JsonSchemaDTO> jsonSchemaDTOs);

    @Named("jsonNodeToString")
    default String jsonNodeToString(JsonNode jsonNode) {
        try {
            return jsonNode != null ? new ObjectMapper().writeValueAsString(jsonNode) : null;
        } catch (Exception e) {
            throw new RuntimeException("Failed to convert JsonNode to String", e);
        }
    }

    @Named("stringToJsonNode")
    default JsonNode stringToJsonNode(String jsonString) {
        try {
            return jsonString != null ? new ObjectMapper().readTree(jsonString) : null;
        } catch (Exception e) {
            throw new RuntimeException("Failed to convert String to JsonNode", e);
        }
    }
}
