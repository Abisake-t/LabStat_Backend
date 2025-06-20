package com.scube.bx.backend.features.ocr;

import com.scube.bx.backend.db.entity.Ocr;
import com.scube.bx.backend.db.mapper.IgnoreAuditableFields;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface OcrMapper {
    OcrMapper INSTANCE = Mappers.getMapper(OcrMapper.class);

    OcrDTO toOcrDTO(Ocr source);

    @IgnoreAuditableFields
    @Mapping(target = "exceptionDetails", ignore = true)
    Ocr toOcr(OcrDTO target);
}