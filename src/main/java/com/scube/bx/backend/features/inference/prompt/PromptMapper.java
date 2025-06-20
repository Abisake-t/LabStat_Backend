package com.scube.bx.backend.features.inference.prompt;

import com.scube.bx.backend.db.entity.Prompt;
import com.scube.bx.backend.db.mapper.IgnoreAuditableFields;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PromptMapper {
    PromptMapper INSTANCE = Mappers.getMapper(PromptMapper.class);

    PromptDTO toPromptDTO(Prompt source);

    @IgnoreAuditableFields
    Prompt toPrompt(PromptDTO target);

    List<Prompt> toPromptList(List<PromptDTO> source);
    List<PromptDTO> toPromptDTOList(List<Prompt> source);

    @IgnoreAuditableFields
    @Mapping(target = "uuid", ignore = true)
    Prompt toPrompt(CreatePromptRequest request);

    @IgnoreAuditableFields
    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "propertiesNoValidation", ignore = true)
    void update(@MappingTarget Prompt target, PromptDTO request);

    List<Prompt> toPromptListFromCreatePromptRequest(List<CreatePromptRequest> request);
}