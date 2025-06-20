package com.scube.bx.backend.db.repository;

import com.scube.audit.auditable.repositories.AuditableEntityRepository;
import com.scube.bx.backend.db.entity.Ocr;
import jakarta.validation.constraints.Size;

import java.util.Optional;

public interface OcrRepository extends  AuditableEntityRepository<Ocr, Long>  {
    Optional<Ocr> findByJobId(@Size(max = 255) String jobId);

    default Ocr findByJobIdOrThrow(@Size(max = 255) String jobId) {
        return findByJobId(jobId).orElseThrow();
    }
}
