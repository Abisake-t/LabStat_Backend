package com.scube.bx.backend.features.comparator.quote.document;

import com.scube.bx.backend.db.dto.AuditableEntityDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.UUID;

@Data
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class QuoteDocumentDTO extends AuditableEntityDto {
    private UUID documentStorageUuid;
    private String originalFileName;
    private String className;
    private String planName;
    private String documentType;
}
