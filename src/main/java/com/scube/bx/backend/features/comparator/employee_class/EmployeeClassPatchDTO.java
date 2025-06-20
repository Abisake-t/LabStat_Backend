package com.scube.bx.backend.features.comparator.employee_class;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
public class EmployeeClassPatchDTO implements IEmployeeClassDTO {
    private UUID uuid;
    private String name;
    private String friendly;
    private Integer order;
    private Map<String, Serializable> classDetails;
    @JsonIgnore
    private Boolean rtqSetFlag;
}
