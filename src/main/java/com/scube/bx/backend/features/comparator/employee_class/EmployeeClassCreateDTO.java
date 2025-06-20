package com.scube.bx.backend.features.comparator.employee_class;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
public class EmployeeClassCreateDTO implements IEmployeeClassDTO {
    @NotEmpty
    private String name;
    private String friendly;
    private Integer order;
    @NotEmpty
    private Map<String, Serializable> classDetails;
    @JsonIgnore
    private Boolean rtqSetFlag;
}
