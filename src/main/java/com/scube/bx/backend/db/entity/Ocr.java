package com.scube.bx.backend.db.entity;

import com.scube.bx.backend.db.converter.HashMapToJsonConverter;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnTransformer;
import org.hibernate.envers.Audited;

import java.io.Serializable;
import java.util.Map;

@Entity
@Table(name = Ocr.TABLE_NAME, indexes = {
        @Index(name = "idx_ocr_job_id", columnList = "job_id")
})
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Audited
public class Ocr extends BaseEntity {
    public static final String TABLE_NAME = "ocr";

    @Convert(converter = HashMapToJsonConverter.class)
    @Column(columnDefinition = "jsonb")
    @ColumnTransformer(write = "?::jsonb")
    private Map<String, Serializable> payload;

    @Size(max = 255)
    private String jobId;
    @Size(max = 255)
    private String provider;

    @Enumerated(EnumType.STRING)
    private Status status;

    @Column(columnDefinition = "TEXT")
    private String text;

    @Column(columnDefinition = "TEXT")
    private String exceptionDetails;

    public enum Status {
        OCR_STARTED,
        OCR_COMPLETE,
        OCR_FAILED
    }

    public boolean isComplete() {
        return Status.OCR_COMPLETE.equals(status);
    }

    public boolean isFailed() {
        return Status.OCR_FAILED.equals(status);
    }
}
