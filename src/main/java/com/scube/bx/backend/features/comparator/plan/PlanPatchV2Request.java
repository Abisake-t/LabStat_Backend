package com.scube.bx.backend.features.comparator.plan;

import com.scube.bx.backend.db.entity.Plan;
import com.scube.bx.backend.features.comparator.employee_class.EmployeeClassPatchDTO;
import com.scube.bx.backend.features.comparator.quote.QuoteMetadata;
import lombok.Builder;
import org.springframework.util.MultiValueMap;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Builder
public record PlanPatchV2Request(UUID planUuid,
                                 List<EmployeeClassPatchDTO> employeeClasses,
                                 MultiValueMap<String, MultipartFile> quotes,
                                 List<QuoteMetadata> quoteMetadata,
                                 String name,
                                 Optional<String> friendly,
                                 Plan.QuoteSortOrder quoteSortOrder) {}

