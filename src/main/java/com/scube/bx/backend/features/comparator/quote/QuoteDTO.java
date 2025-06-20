package com.scube.bx.backend.features.comparator.quote;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.scube.bx.backend.db.dto.AuditableEntityDto;
import com.scube.bx.backend.db.entity.Quote;
import com.scube.bx.backend.features.comparator.employee_class.EmployeeClassQuoteDTO;
import com.scube.bx.backend.features.comparator.quote.document.QuoteDocumentDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;


@Data
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
public class QuoteDTO extends AuditableEntityDto implements IQuoteDto {
    private QuoteDTOWithUIFields.QuoteCarrierDTO carrier;
    private List<EmployeeClassQuoteDTO> employeeClasses;
    private List<QuoteDocumentDTO> documents;
    private Quote.Status status;
    private List<String> exceptions;
    private boolean isComplete;
    private Quote.Type quoteType;
    private Integer displayOrder;

    @JsonProperty("totalMonthlyPremiums")
    public BigDecimal totalMonthlyPremiums() {
        return employeeClasses.stream().map(EmployeeClassQuoteDTO::getTotalMonthlyPremiums)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}

