package com.scube.bx.backend.db.mapper;

import org.mapstruct.Mapping;

@Mapping(target = "propertiesNoValidation", ignore = true)
@Mapping(target = "childAssociations", ignore = true)
@Mapping(target = "childAssociationGetter", ignore = true)
@Mapping(target = "parentAssociations", ignore = true)
@Mapping(target = "parentAssociationGetter", ignore = true)
@Mapping(target = "newToBeSavedChildAssociables", ignore = true)
@Mapping(target = "newToBeSavedParentAssociables", ignore = true)
@Mapping(target = "toBeDeletedChildAssociable", ignore = true)
@Mapping(target = "toBeDeletedParentAssociable", ignore = true)
@Mapping(target = "childAssociables", ignore = true)
@Mapping(target = "parentAssociables", ignore = true)
@Mapping(target = "newToBeSavedAssociations", ignore = true)
@Mapping(target = "toBeDeletedAssociations", ignore = true)
public @interface IgnoreAssociationFields {
}
