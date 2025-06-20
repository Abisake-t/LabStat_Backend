package com.scube.bx.backend.db.repository;

import com.scube.audit.auditable.repositories.AuditableEntityRepository;
import com.scube.bx.backend.db.entity.UIField;
import jakarta.validation.constraints.Size;
import org.mapstruct.Named;
import org.springframework.cache.annotation.Cacheable;

import java.util.Optional;

public interface UIFieldRepository extends AuditableEntityRepository<UIField, Long> {
    Optional<UIField> findByName(@Size(max = 255) String name);

    @Cacheable("uiField")
    default UIField findByNameOrThrow(@Size(max = 255) String name) {
        return findByName(name).orElseThrow(
                () -> new IllegalArgumentException("UI Field with name " + name + " does not exist.")
        );
    }

    @Cacheable("uiField")
    @Named("findByNameOrNull")
    default UIField findByNameOrNull(@Size(max = 255) String name) {
        return findByName(name).orElse(null);
    }
}
