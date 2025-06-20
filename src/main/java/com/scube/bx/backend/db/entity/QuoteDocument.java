package com.scube.bx.backend.db.entity;

import com.scube.bx.backend.features.comparator.quote.QuoteFile;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.envers.Audited;

import java.util.UUID;

import static org.apache.commons.lang3.StringUtils.defaultString;

@Entity
@Table(name = QuoteDocument.TABLE_NAME, indexes = {
        @Index(name = "idx_quote_document_ocr_id", columnList = "ocr_id"),
        @Index(name = "idx_quote_document_document_storage_uuid", columnList = "document_storage_uuid")
})
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Audited
public class QuoteDocument extends BaseEntity {
    public static final String TABLE_NAME = "quote_document";

    private UUID documentStorageUuid;
    @Size(max = 255)
    private String originalFileName;
    @Size(max = 255)
    private String className;
    @Size(max = 255)
    private String planName;
    @Size(max = 255)
    private String documentType;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "quote_id")
    private Quote quote;

    @OneToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "ocr_id", referencedColumnName="id")
    private Ocr ocr;

    public String getOcrText() {
        return this.ocr != null ? defaultString(this.ocr.getText()) : "";
    }

    public boolean isOcrComplete() {
        return this.ocr != null && this.ocr.isComplete();
    }

    public boolean isOcrFailed() {
        return this.ocr != null && this.ocr.isFailed();
    }

    public QuoteDocument(@NonNull QuoteFile file) {
        if (file.getMetadata() == null) {
            throw new IllegalArgumentException("Metadata cannot be null");
        }
        this.originalFileName = file.getMetadata().getFileName();
        this.documentStorageUuid = file.getMetadata().getDocumentStorageUuid();
        this.className = file.getMetadata().getClassName();
        this.planName = file.getMetadata().getPlanName();
        this.documentType = file.getMetadata().getDocumentType();

        if(file.getMetadata().getOther() != null) {
            this.setProperties(file.getMetadata().getOther());
        }

    }
}
