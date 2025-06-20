package com.scube.bx.backend.db.repository;

import com.scube.audit.auditable.repositories.AuditableEntityRepository;
import com.scube.bx.backend.db.entity.JsonSchema;
import jakarta.validation.constraints.Size;

import java.util.Optional;

public interface JsonSchemaRepository extends AuditableEntityRepository<JsonSchema, Long> {
    Optional<JsonSchema> findByName(@Size(max = 255) String name);

    default JsonSchema findByNameOrThrow(@Size(max = 255) String name) {
        return findByName(name).orElseThrow(
                () -> new IllegalArgumentException("Json Schema with name " + name + " does not exist.")
        );
    }
}
