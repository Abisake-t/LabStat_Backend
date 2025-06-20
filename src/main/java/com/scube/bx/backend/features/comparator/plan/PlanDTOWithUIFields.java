package com.scube.bx.backend.features.comparator.plan;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.scube.bx.backend.db.dto.AuditableEntityDto;
import com.scube.bx.backend.db.entity.Plan;
import com.scube.bx.backend.features.comparator.employee_class.EmployeeClassDTO;
import com.scube.bx.backend.features.comparator.quote.QuoteDTOWithUIFields;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;
import java.util.stream.Collectors;

import static com.scube.bx.backend.features.comparator.util.ComparatorUtil.getQuoteComparator;

@Data
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
public class PlanDTOWithUIFields extends AuditableEntityDto {
    private List<EmployeeClassDTO> rtqs;
    @JsonIgnore
    private List<QuoteDTOWithUIFields> quotes;
    private String name;
    private Plan.Status planStatus;
    private String friendly;
    private Boolean extractRtqFromQuote;
    private Plan.QuoteSortOrder quoteSortOrder;
    private Boolean detailsConfirmed;
    private Boolean backendRtqExtraction;

    @JsonProperty("quotes")
    public List<QuoteDTOWithUIFields> sortedQuotes() {
        if (quotes == null) {
            return null;
        }

        List<QuoteDTOWithUIFields> sorted = quotes.stream()
                .sorted(getQuoteComparator(Plan.QuoteSortOrder.LOWEST_PRICE, planStatus))
                .collect(Collectors.toList());

        for (int i = 0; i < sorted.size(); i++) {
            sorted.get(i).setDisplayOrder(i);
        }

        return sorted;
    }
}
