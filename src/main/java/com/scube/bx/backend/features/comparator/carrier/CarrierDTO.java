package com.scube.bx.backend.features.comparator.carrier;

import com.fasterxml.jackson.databind.JsonNode;
import com.scube.audit.auditable.properties.Properties;
import com.scube.bx.backend.features.inference.prompt.PromptDTO;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
public class CarrierDTO {
    private String name;
    private String description;
    private UUID uuid;
    private Properties properties;
    private List<PromptDTO> prompts;
    private JsonNode defaultValues;
}
