package com.scube.bx.backend.db.mapper;

import org.mapstruct.Mapping;

@Mapping(target = "id", ignore = true)
@Mapping(target = "properties", ignore = true)
@Mapping(target = "createdBy", ignore = true)
@Mapping(target = "createdDate", ignore = true)
@Mapping(target = "lastModifiedBy", ignore = true)
@Mapping(target = "lastModifiedDate", ignore = true)
@Mapping(target = "conversionReference", ignore = true)
public @interface IgnoreAuditableFields {
}