package com.scube.bx.backend.features.config;

import com.scube.bx.backend.features.comparator.carrier.CarrierMapper;
import com.scube.bx.backend.features.inference.prompt.PromptMapper;
import com.scube.bx.backend.features.schema.JsonSchemaMapper;
import com.scube.bx.backend.features.ui.UIMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses={JsonSchemaMapper.class, UIMapper.class, PromptMapper.class, CarrierMapper.class})
public interface ConfigMapper {
    @Mapping(target = "appProperties", source = "appProperties")
    ConfigAggregateDTO toDTO(ConfigAggregate source);
}