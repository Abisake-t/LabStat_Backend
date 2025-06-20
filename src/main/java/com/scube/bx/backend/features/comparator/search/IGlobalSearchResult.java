package com.scube.bx.backend.features.comparator.search;

import java.util.UUID;

public interface IGlobalSearchResult {
    String getEntityType();
    UUID getUuid();
    String getPrimaryDisplay();
    String getSecondaryDisplay();
    String getThirdDisplay();
    String getStatus();
}
