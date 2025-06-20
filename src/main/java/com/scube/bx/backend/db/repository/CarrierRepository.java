package com.scube.bx.backend.db.repository;

import com.scube.audit.auditable.repositories.AuditableEntityRepository;
import com.scube.bx.backend.db.entity.Carrier;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CarrierRepository extends  AuditableEntityRepository<Carrier, Long>  {
    Optional<Carrier> findByName(@Size(max = 255) String carrierName);

    default Carrier findByNameOrThrow(@Size(max = 255) String carrierName) {
        return findByName(carrierName).orElseThrow(
                () -> new IllegalArgumentException("Carrier with name " + carrierName + " does not exist.")
        );
    }

    @Query(nativeQuery = true, value= """
    SELECT CASE WHEN COUNT(c) > 0
    THEN true ELSE false END
    FROM carrier c
    WHERE REGEXP_REPLACE(LOWER(c.name), '[^a-zA-Z]', '', 'g')
    = REGEXP_REPLACE(LOWER(:name), '[^a-zA-Z]', '', 'g')
    """)
    boolean existsByName(@Size(max = 255) @Param("name") String name);

    @Query(nativeQuery = true, value= """
        SELECT * FROM carrier c
            WHERE REGEXP_REPLACE(LOWER(c.name), '[^a-zA-Z]', '', 'g')
                  LIKE REGEXP_REPLACE(LOWER(:name), '[^a-zA-Z]', '', 'g');
    """)
    Optional<Carrier> fuzzyFind(@Size(max = 255) @Param("name") String name);

}
