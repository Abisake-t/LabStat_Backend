package com.scube.bx.backend.features.comparator.employee_class;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.scube.bx.backend.db.dto.AuditableEntityDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Map;

@Data
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
public class EmployeeClassQuoteDTOWithUIFields extends AuditableEntityDto {
    private String name;
    private String friendly;
    private Integer order;
    @JsonIgnore
    private BigDecimal totalMonthlyPremiums;
    @JsonIgnore
    private JsonNode quoteDetails;
    @JsonIgnore
    private static final ObjectMapper objectMapper = new ObjectMapper();

    @JsonAnyGetter
    public Map<String, Serializable> getQuoteDetails() {
        return objectMapper.convertValue(quoteDetails, Map.class);
    }
}
