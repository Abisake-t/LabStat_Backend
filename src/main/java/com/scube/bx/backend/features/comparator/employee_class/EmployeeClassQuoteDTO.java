package com.scube.bx.backend.features.comparator.employee_class;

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
public class EmployeeClassQuoteDTO extends AuditableEntityDto {
    private String name;
    private String friendly;
    private Integer order;
    private BigDecimal totalMonthlyPremiums;
    public Map<String, Serializable> quoteDetails;
}
