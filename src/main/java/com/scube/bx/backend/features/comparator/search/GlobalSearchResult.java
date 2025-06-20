package com.scube.bx.backend.features.comparator.search;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GlobalSearchResult implements IGlobalSearchResult {
    private String entityType;
    private UUID uuid;
    private String primaryDisplay;
    private String secondaryDisplay;
    private String thirdDisplay;
    private String status;
}
