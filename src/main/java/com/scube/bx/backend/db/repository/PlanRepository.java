package com.scube.bx.backend.db.repository;

import com.scube.audit.auditable.repositories.AuditableEntityRepository;
import com.scube.bx.backend.db.entity.Plan;
import com.scube.bx.backend.features.comparator.plan.PlanStatusDTO;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface PlanRepository extends  AuditableEntityRepository<Plan, Long>  {

    @Query(value = """
        SELECT p.name, p.friendly, p.plan_uuid as uuid, p.plan_id as id
        FROM plan p
        WHERE p.plan_uuid = :uuid
        """, nativeQuery = true)
    Optional<PlanStatusDTO.PlanProjection> findByUuidAndFetchMinimal(@Param("uuid") UUID uuid);
}
