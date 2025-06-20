package com.scube.bx.backend.features.comparator.employee_class;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.scube.bx.backend.db.dto.AuditableEntityDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Map;


@Data
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
public class EmployeeClassDTO extends AuditableEntityDto implements IEmployeeClassDTO {
    private String name;
    private String friendly;
    private Integer displayOrder;
    private Map<String, Serializable> classDetails;
    @JsonIgnore
    private Boolean rtqSetFlag;
}


