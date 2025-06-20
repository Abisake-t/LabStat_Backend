package com.scube.bx.backend.features.schema;

import com.fasterxml.jackson.databind.JsonNode;
import com.scube.bx.backend.db.dto.AuditableEntityDto;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
public class JsonSchemaDTO extends AuditableEntityDto {
    @NotEmpty
    private String name;
    @NotNull
    private JsonNode schema;
}
