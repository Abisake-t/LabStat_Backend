package com.scube.bx.backend.features.ocr;

import com.scube.audit.auditable.properties.Properties;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serializable;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Data
@AllArgsConstructor
public class OcrDTO {
    private Map<String, Serializable> payload;
    private UUID jobId;
    private String status;
    private String provider;
    private String text;
    private UUID uuid;
    private Properties properties;
    private String createdBy;
    private Instant createdDate;
    private String lastModifiedBy;
    private Instant lastModifiedDate;
}
