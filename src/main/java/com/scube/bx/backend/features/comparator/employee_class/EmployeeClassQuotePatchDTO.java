package com.scube.bx.backend.features.comparator.employee_class;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serializable;
import java.util.Map;
import java.util.UUID;

@Data
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class EmployeeClassQuotePatchDTO {
    @NotNull
    private UUID uuid;
    private String name;
    private String friendly;
    private Integer order;
    private Map<String, Serializable> quoteDetails;
}
