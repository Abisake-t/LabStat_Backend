package com.scube.bx.backend.db.dto;

import com.scube.audit.auditable.properties.Properties;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public abstract class AuditableEntityDto {
    private UUID uuid;
    private Properties properties = new Properties();
    private String createdBy;
    private Instant createdDate;
    private String lastModifiedBy;
    private Instant lastModifiedDate;
}
