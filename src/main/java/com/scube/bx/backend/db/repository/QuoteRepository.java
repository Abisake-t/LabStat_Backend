package com.scube.bx.backend.db.repository;

import com.scube.audit.auditable.repositories.AuditableEntityRepository;
import com.scube.bx.backend.db.entity.Quote;
import com.scube.bx.backend.features.comparator.plan.PlanStatusDTO;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface QuoteRepository extends  AuditableEntityRepository<Quote, Long>  {

    @Query(value = """
        SELECT c.name as "carrierName", c.carrier_uuid as "carrierUuid", c.description as "carrierDescription", q.quote_uuid as uuid, q.status 
        FROM quote q
        INNER JOIN carrier c on q.carrier_id = c.carrier_id
        WHERE q.plan_id = :planId
        """, nativeQuery = true)
    List<PlanStatusDTO.QuoteProjection> findQuotesByPlanId(@Param("planId") Long planId);
}
