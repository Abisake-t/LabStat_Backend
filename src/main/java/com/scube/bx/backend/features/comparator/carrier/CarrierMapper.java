package com.scube.bx.backend.features.comparator.carrier;

import com.scube.bx.backend.db.entity.Carrier;
import com.scube.bx.backend.db.mapper.IgnoreAuditableFields;
import com.scube.bx.backend.db.mapper.IgnoreUuid;
import com.scube.bx.backend.features.inference.prompt.PromptMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", uses = {PromptMapper.class})
public interface CarrierMapper {

    @Mapping(target="defaultValues", expression="java(carrier.getDefaultValuesAsJsonNode())")
    CarrierDTO toCarrierDTO(Carrier carrier);
    List<CarrierDTO> toCarrierDTOList(List<Carrier> carriers);

    @Mapping(target="defaultValues", expression="java(carrier.getDefaultValuesAsJsonNode())")
    CarrierDTONoPrompts toCarrierDTONoPrompts(Carrier carrier);
    List<CarrierDTONoPrompts> toCarrierDTONoPromptsList(List<Carrier> carriers);
    
    @IgnoreAuditableFields
    @IgnoreUuid
    @Mapping(target="prompts", ignore = true)
    @Mapping(target="propertiesNoValidation", ignore = true)
    Carrier toCarrier(CreateCarrierDTO createCarrierDTO);
    List<Carrier> toCarrierListFromCreateDTO(List<CreateCarrierDTO> createCarrierDTOs);

    @IgnoreAuditableFields
    @IgnoreUuid
    @Mapping(target="prompts", ignore = true)
    @Mapping(target="propertiesNoValidation", ignore = true)
    Carrier toCarrier(UpdateCarrierDTO dto);
}