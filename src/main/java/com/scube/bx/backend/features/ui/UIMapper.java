package com.scube.bx.backend.features.ui;

import com.scube.bx.backend.db.entity.UIField;
import com.scube.bx.backend.db.mapper.IgnoreAuditableFields;
import com.scube.bx.backend.db.repository.UIFieldRepository;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring", uses = {UIFieldRepository.class})
public interface UIMapper {
    @Mapping(target = "parent", source = "parent.name")
    UIFieldDTO toDTO(UIField source);
    List<UIFieldDTO> toDTO(List<UIField> source);

    @Mapping(target = "parent", source = "parent", qualifiedByName = "findByNameOrNull")
    @IgnoreAuditableFields
    @Mapping(target = "children", ignore = true)
    @Mapping(target = "propertiesNoValidation", ignore = true)
    UIField toEntity(UIFieldDTO source);

    default List<UIField> toEntity(List<UIFieldDTO> source) {
        return source.stream().map(this::toEntity).toList();
    }

    @Mapping(target = "children", ignore = true)
    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "propertiesNoValidation", ignore = true)
    @Mapping(target = "parent", source = "parent", qualifiedByName = "findByNameOrNull")
    @IgnoreAuditableFields
    UIField update(UIFieldDTO source, @MappingTarget UIField target);

    Field toField(UIField source);
    @Mapping(target = "groupName", source = "name")
    Group toGroup(UIField source);
}