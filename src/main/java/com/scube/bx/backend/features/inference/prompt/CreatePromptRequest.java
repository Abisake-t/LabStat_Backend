package com.scube.bx.backend.features.inference.prompt;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.scube.bx.backend.db.entity.Prompt;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class CreatePromptRequest {
    @NotEmpty
    private String name;
    @NotNull
    private Prompt.Type type;
    @NotEmpty
    private String text;
    private String model;
    private BigDecimal temperature;
    private BigDecimal topP;
    private Integer maxTokens;
    private Integer topK;
    private Boolean chainingEnabled;
    private String nextPrompt;
}
