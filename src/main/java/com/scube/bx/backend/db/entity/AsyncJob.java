package com.scube.bx.backend.db.entity;

import com.scube.bx.backend.db.converter.HashMapToJsonConverter;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnTransformer;
import org.hibernate.envers.Audited;

import java.io.Serializable;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = AsyncJob.TABLE_NAME)
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Audited
public class AsyncJob extends BaseEntity {
    public static final String TABLE_NAME = "async_job";

    private UUID sourceUuid;

    @Convert(converter = HashMapToJsonConverter.class)
    @Column(columnDefinition = "jsonb")
    @ColumnTransformer(write = "?::jsonb")
    private Map<String, Serializable> result;

    @Enumerated(EnumType.STRING)
    private Status status;

    @Column(columnDefinition = "TEXT")
    private String exceptionDetails;

    public enum Status {
        IN_PROGRESS,
        COMPLETED,
        FAILED
    }
}


