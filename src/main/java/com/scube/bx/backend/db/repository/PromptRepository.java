package com.scube.bx.backend.db.repository;

import com.scube.audit.auditable.repositories.AuditableEntityRepository;
import com.scube.bx.backend.db.entity.Prompt;
import jakarta.validation.constraints.Size;

import java.util.Optional;

public interface PromptRepository extends  AuditableEntityRepository<Prompt, Long>  {
    Optional<Prompt> findByName(@Size(max = 255) String promptName);

    boolean existsByName(@Size(max = 255) String name);
}
