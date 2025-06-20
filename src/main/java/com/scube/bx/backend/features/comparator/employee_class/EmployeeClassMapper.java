package com.scube.bx.backend.features.comparator.employee_class;

import com.scube.bx.backend.db.entity.EmployeeClass;
import com.scube.bx.backend.db.mapper.IgnoreAuditableFields;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface EmployeeClassMapper {
    @Mapping(target = "classDetails", source = "rtq")
    EmployeeClassDTO toEmployeeClassDTO(EmployeeClass ec);
    List<EmployeeClassDTO> toEmployeeClassDTO(List<EmployeeClass> ec);

    @Mapping(target = "displayOrder", source = "order")
    @Mapping(target = "plan", ignore = true)
    @Mapping(target = "employeeClassQuotes", ignore = true)
    @IgnoreAuditableFields
    @Mapping(target = "propertiesNoValidation", ignore = true)
    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "classFields", ignore = true)
    @Mapping(target = "rtq", ignore = true)
    @Mapping(target = "orCalculateClassFields", ignore = true)
    @Mapping(source = "classDetails", target = "rtqFromObject")
    EmployeeClass toEmployeeClassEntity(EmployeeClassCreateDTO dto);
    List<EmployeeClass> toEmployeeClassEntity(List<EmployeeClassCreateDTO> dto);

    @Mapping(target = "displayOrder", source = "order")
    @Mapping(target = "plan", ignore = true)
    @Mapping(target = "employeeClassQuotes", ignore = true)
    @IgnoreAuditableFields
    @Mapping(target = "propertiesNoValidation", ignore = true)
    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "classFields", ignore = true)
    @Mapping(target = "rtq", ignore = true)
    @Mapping(target = "orCalculateClassFields", ignore = true)
    @Mapping(source = "classDetails", target = "rtqFromObject")
    EmployeeClass toEntityFromPatchDTO(EmployeeClassPatchDTO dto);
    List<EmployeeClass> toEntityFromPatchDTO(List<EmployeeClassPatchDTO> dto);
}