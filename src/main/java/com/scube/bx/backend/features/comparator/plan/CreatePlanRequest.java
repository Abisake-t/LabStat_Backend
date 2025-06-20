package com.scube.bx.backend.features.comparator.plan;

import com.scube.bx.backend.db.entity.Proposal;
import com.scube.bx.backend.features.comparator.employee_class.EmployeeClassCreateDTO;
import com.scube.bx.backend.features.comparator.quote.CreateQuoteDTO;
import lombok.Builder;

import java.util.List;
import java.util.Optional;

@Builder
public record  CreatePlanRequest(Proposal proposal,
                                List<EmployeeClassCreateDTO> employeeClasses,
                                String name,
                                Optional<String> friendly,
                                List<CreateQuoteDTO> quotes,
                                 Boolean extractRtqFromQuote,
                                 Boolean detailsConfirmed,
        Boolean setBackendRtqExtraction) {}