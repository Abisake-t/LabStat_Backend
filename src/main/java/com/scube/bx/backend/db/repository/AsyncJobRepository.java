package com.scube.bx.backend.db.repository;

import com.scube.audit.auditable.repositories.AuditableEntityRepository;
import com.scube.bx.backend.db.entity.AsyncJob;

import java.util.List;
import java.util.UUID;

public interface AsyncJobRepository extends AuditableEntityRepository<AsyncJob, Long> {
    List<AsyncJob> findBySourceUuid(UUID sourceUuid);

    List<AsyncJob> findBySourceUuidOrderByCreatedDateDesc(UUID sourceUuid);
}
