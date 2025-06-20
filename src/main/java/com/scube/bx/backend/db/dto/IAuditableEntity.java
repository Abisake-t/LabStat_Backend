package com.scube.bx.backend.db.dto;

import com.scube.audit.auditable.properties.Properties;

import java.time.Instant;
import java.util.UUID;

public interface IAuditableEntity {
    UUID getUuid();
    Properties getProperties();
    String getCreatedBy();
    Instant getCreatedDate();
    String getLastModifiedBy();
    Instant getLastModifiedDate();
}
