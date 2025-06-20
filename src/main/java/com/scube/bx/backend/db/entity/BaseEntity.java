package com.scube.bx.backend.db.entity;

import com.scube.audit.auditable.entity.AuditableEntity;
import jakarta.persistence.MappedSuperclass;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@MappedSuperclass
@SuperBuilder
@NoArgsConstructor
public abstract class BaseEntity extends AuditableEntity {
}