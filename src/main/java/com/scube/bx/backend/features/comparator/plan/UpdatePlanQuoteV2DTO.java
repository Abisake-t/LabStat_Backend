package com.scube.bx.backend.features.comparator.plan;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.scube.bx.backend.features.comparator.employee_class.EmployeeClassQuotePatchDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class UpdatePlanQuoteV2DTO {
    private String carrier;
    private UUID uuid;
    private List<EmployeeClassQuotePatchDTO> employeeClasses;
}
