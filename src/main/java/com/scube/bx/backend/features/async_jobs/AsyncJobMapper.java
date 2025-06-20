package com.scube.bx.backend.features.async_jobs;

import com.scube.bx.backend.db.entity.AsyncJob;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AsyncJobMapper {

    @Mapping(source = "uuid", target = "asyncJobUuid")
    AsyncJobDto toDTO(AsyncJob source);
    List<AsyncJobDto> toDTO(List<AsyncJob> source);
}