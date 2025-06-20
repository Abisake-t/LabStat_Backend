package com.scube.bx.backend.db.repository;

import com.scube.audit.auditable.repositories.AuditableEntityRepository;
import com.scube.bx.backend.db.entity.Proposal;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface ProposalRepository extends  AuditableEntityRepository<Proposal, Long>  {
    List<Proposal> findAllByUser_Uuid(@NotNull UUID uuid);

    boolean existsByCode(@Size(max = 255) String code);

    @Query(nativeQuery = true,
            value = "select * from fn_proposal_search(:q)",
            countQuery = "SELECT COUNT(*) FROM fn_proposal_search(:q)")
    Page<Proposal> search(@Size(max = 255) String q, Pageable pageable);
}
