package com.scube.bx.backend.db.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.envers.Audited;

import java.math.BigDecimal;

@Entity
@Table(name = Prompt.TABLE_NAME)
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Audited
public class Prompt extends BaseEntity {
    public static final String TABLE_NAME = "prompt";

    @Column(unique = true)
    @Size(max = 255)
    private String name;

    @Size(max = 255)
    private String model;
    private BigDecimal temperature;
    @Column(name="top_p")
    private BigDecimal topP;
    private Integer maxTokens;
    @Column(name="top_k")
    private Integer topK;

    @Enumerated(EnumType.STRING)
    private Type type;

    @Column(columnDefinition = "TEXT")
    private String text;

    private Boolean chainingEnabled;
    @Size(max = 255)
    private String nextPrompt;

    public enum Type {
        GENERAL,
        CARRIER_MAIN_MULTICLASS,
        CARRIER_ALTERNATE_MULTICLASS,
        CARRIER_MAIN_RTQ,
        CARRIER_ALTERNATE_RTQ,
        CARRIER_GENERAL_QUOTE,
        CARRIER_SPECIFIC_GOALS,
        CARRIER_SPECIFIC_INSTRUCTIONS,
        CARRIER_ADDITIONAL_DATA_EXTRACTION_INFERENCE_PROMPT,
        CURRENT_QUOTE_CARRIER_SPECIFIC_GOALS,
        CURRENT_QUOTE_CARRIER_SPECIFIC_INSTRUCTIONS,
        CURRENT_QUOTE_CARRIER_ADDITIONAL_DATA_EXTRACTION_INFERENCE_PROMPT
    }
}
