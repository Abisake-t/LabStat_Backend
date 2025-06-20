package com.scube.bx.backend.features.comparator.plan;

import com.scube.bx.backend.db.dto.AuditableEntityDto;
import com.scube.bx.backend.db.entity.Plan;
import com.scube.bx.backend.features.comparator.employee_class.EmployeeClassPatchDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
public class UpdatePlanDTO extends AuditableEntityDto {
    private List<EmployeeClassPatchDTO> rtqs;
    private String name;
    private String friendly;
    private Plan.QuoteSortOrder quoteSortOrder;
}
