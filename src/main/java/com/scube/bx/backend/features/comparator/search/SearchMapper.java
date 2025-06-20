package com.scube.bx.backend.features.comparator.search;

import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface SearchMapper {
    GlobalSearchResult toIMPL(IGlobalSearchResult source);
    List<GlobalSearchResult> toIMPL(List<IGlobalSearchResult> source);
}