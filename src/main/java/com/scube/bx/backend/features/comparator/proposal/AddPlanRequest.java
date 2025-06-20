package com.scube.bx.backend.features.comparator.proposal;

import com.scube.bx.backend.features.comparator.employee_class.EmployeeClassCreateDTO;
import com.scube.bx.backend.features.comparator.quote.QuoteMetadata;
import lombok.Builder;
import org.springframework.util.MultiValueMap;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Builder
public record AddPlanRequest(UUID proposalUuid,
                             List<EmployeeClassCreateDTO> employeeClasses,
                             MultiValueMap<String, MultipartFile> quotes,
                             List<QuoteMetadata> quoteMetadata,
                             String name,
                             Optional<String> friendly) {}

