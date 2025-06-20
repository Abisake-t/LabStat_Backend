package com.scube.bx.backend.features.comparator.plan;

import com.scube.bx.backend.db.entity.Plan;
import com.scube.bx.backend.features.comparator.employee_class.EmployeeClassMapper;
import com.scube.bx.backend.features.comparator.quote.QuoteMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", uses={QuoteMapper.class, EmployeeClassMapper.class})
public interface PlanMapper {
    @Mapping(target = "rtqs", source = "employeeClasses")
    @Mapping(target = "planStatus", source = "status")
    PlanDTOWithUIFields toPlanDTOWithUIFields(Plan source);
    List<PlanDTOWithUIFields> toPlanDTOWithUIFields(List<Plan> source);

    @Mapping(target = "rtqs", source = "employeeClasses")
    @Mapping(target = "planStatus", source = "status")
    PlanDTO toPlanDTO(Plan source);
    List<PlanDTO> toPlanDTO(List<Plan> source);

    PlanStatusDTO toPlanStatusDTO(PlanStatusDTO.PlanProjection plan, List<PlanStatusDTO.QuoteProjection> quotes);

    @Mapping(target = "carrier.name", source = "carrierName")
    @Mapping(target = "carrier.description", source = "carrierDescription")
    @Mapping(target = "carrier.uuid", source = "carrierUuid")
    PlanStatusDTO.QuoteStatusDTO toQuoteStatusDTO(PlanStatusDTO.QuoteProjection quote);
}