package com.scube.bx.backend.features.config;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.scube.bx.backend.features.comparator.carrier.UpdateCarrierDTO;
import com.scube.bx.backend.features.inference.prompt.PromptDTO;
import com.scube.bx.backend.features.schema.JsonSchemaDTO;
import com.scube.bx.backend.features.ui.UIFieldDTO;
import lombok.Builder;

import java.util.List;
import java.util.Map;

@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public record PutConfigAggregateDTO(
        List<JsonSchemaDTO> jsonSchemas,
        List<UIFieldDTO> uiFields,
        List<PromptDTO> prompts,
        List<UpdateCarrierDTO> carriers,
        Map<String, String> appProperties
) {}
