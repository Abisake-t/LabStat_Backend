package com.scube.bx.backend.features.comparator.quote;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.scube.audit.auditable.properties.Properties;
import com.scube.bx.backend.db.dto.AuditableEntityDto;
import com.scube.bx.backend.db.entity.Quote;
import com.scube.bx.backend.features.comparator.employee_class.EmployeeClassQuoteDTOWithUIFields;
import com.scube.bx.backend.features.comparator.quote.document.QuoteDocumentDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.UUID;


@Data
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
public class QuoteDTOWithUIFields extends AuditableEntityDto implements IQuoteDto {
    private QuoteCarrierDTO carrier;
    private List<EmployeeClassQuoteDTOWithUIFields> employeeClasses;
    private List<QuoteDocumentDTO> documents;
    private Quote.Status status;
    private List<String> exceptions;
    private boolean isComplete;
    private Quote.Type quoteType;
    private Integer displayOrder;

    @Data
    @AllArgsConstructor
    public static class QuoteCarrierDTO {
        private String name;
        private String description;
        private UUID uuid;
        private Properties properties;
    }

    @JsonProperty("totalMonthlyPremiums")
    public BigDecimal totalMonthlyPremiums() {
        return employeeClasses.stream().map(EmployeeClassQuoteDTOWithUIFields::getTotalMonthlyPremiums)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}

