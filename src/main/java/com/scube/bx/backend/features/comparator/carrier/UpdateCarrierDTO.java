package com.scube.bx.backend.features.comparator.carrier;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.scube.bx.backend.features.inference.prompt.CreatePromptRequest;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class UpdateCarrierDTO implements ICarrierDTO {
    private UUID uuid;
    private String name;
    private String description;
    private List<String> promptNames;
    private List<UUID> promptUuids;
    private List<CreatePromptRequest> prompts;
    private JsonNode defaultValues;
}
