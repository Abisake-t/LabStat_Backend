package com.scube.bx.backend.db.repository;

import com.scube.audit.auditable.repositories.AuditableEntityRepository;
import com.scube.bx.backend.db.entity.Customer;
import com.scube.bx.backend.features.comparator.search.IGlobalSearchResult;
import jakarta.validation.constraints.Size;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface CustomerRepository extends  AuditableEntityRepository<Customer, Long>  {
    Optional<Customer> findByName(@Size(max = 255) String name);

    default Customer findByNameOrThrow(@Size(max = 255) String name) {
        return findByName(name).orElseThrow();
    }

    @Query(
            value = "SELECT * FROM fn_customer_search(:q)",
            countQuery = "SELECT COUNT(*) FROM fn_customer_search(:q)",
            nativeQuery = true
    )
    Page<Customer> search(@Size(max = 255) String q, Pageable pageable);

    @Query(nativeQuery = true,
            value = "select * from fn_global_search(:q)",
            countQuery = "SELECT COUNT(*) FROM fn_global_search(:q)")
    Page<IGlobalSearchResult> globalSearch(@Size(max = 255) String q, Pageable pageable);

    @Query(
            value = "SELECT * FROM customer",
            countQuery = "SELECT count(*) FROM customer",
            nativeQuery = true
    )
    Page<Customer> findAllWithoutProposals(Pageable pageable);
}
