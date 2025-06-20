package com.scube.bx.backend.db.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.util.ObjectUtils;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = JsonFieldHistory.TABLE_NAME,
        indexes = {
                @Index(name = "idx_json_field_history_source_uuid", columnList = "source_uuid")
        }
)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Audited
public class JsonFieldHistory {
    public static final String TABLE_NAME = "json_field_history";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "json_field_history_id")
    private Long id;
    @Column(name = "json_field_history_uuid", unique = true, nullable = false, columnDefinition = "UUID DEFAULT gen_random_uuid()")
    private UUID uuid;

    @Column(nullable = false)
    private UUID sourceUuid;

    @Column(nullable = false, columnDefinition = "text")
    private String fieldPath;

    @Column(columnDefinition = "jsonb")
    private String oldValue;

    @Column(columnDefinition = "jsonb")
    private String newValue;

    @CreatedBy
    @Column( name = "created_by", nullable = false, updatable = false)
    @Size(max = 255)
    private  String createdBy = "anonymous";

    @CreatedDate
    @Column(name = "created_date", nullable = false, updatable = false)
    private Instant createdDate = Instant.now();

    @PrePersist
    public void prePersist() {
        if (ObjectUtils.isEmpty(this.uuid)) {
            this.uuid = UUID.randomUUID();
        }
    }
}
