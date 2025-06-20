package com.scube.bx.backend.db.mapper;

import org.mapstruct.Mapping;

@Mapping(target = "uuid", ignore = true)
public @interface IgnoreUuid {
    
}
