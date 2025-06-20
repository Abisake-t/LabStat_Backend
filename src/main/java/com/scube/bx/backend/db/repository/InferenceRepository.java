package com.scube.bx.backend.db.repository;

import com.scube.audit.auditable.repositories.AuditableEntityRepository;
import com.scube.bx.backend.db.entity.EmployeeClassQuote;
import com.scube.bx.backend.db.entity.Inference;
import com.scube.bx.backend.db.entity.Quote;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface InferenceRepository extends AuditableEntityRepository<Inference, Long> {

    @Query(value = """
    SELECT i.*
    FROM employee_class_quote_inference ecqi
    JOIN inference i ON ecqi.inference_id = i.inference_id
    WHERE ecqi.employee_class_quote_id = :employeeClassQuoteId
    ORDER BY i.created_date DESC
    LIMIT 1
    """, nativeQuery = true)
    Optional<Inference> getLastECQInference(@Param("employeeClassQuoteId") Long employeeClassQuoteId);

    @Query(value = """
    SELECT i.*
    FROM employee_class_quote_inference ecqi
    JOIN inference i ON ecqi.inference_id = i.inference_id
    WHERE ecqi.employee_class_quote_id = :employeeClassQuoteId
    ORDER BY i.created_date ASC
    LIMIT 1
    """, nativeQuery = true)
    Optional<Inference> getFirstECQInference(@Param("employeeClassQuoteId") Long employeeClassQuoteId);

    default Optional<Inference> getFirstInference(EmployeeClassQuote employeeClassQuote) {
        return getFirstECQInference(employeeClassQuote.getId());
    }

    default Optional<Inference> getLastInference(EmployeeClassQuote employeeClassQuote) {
        return getLastECQInference(employeeClassQuote.getId());
    }

    @Query(value = """
    SELECT i.*
    FROM quote_inference qi
    JOIN inference i ON qi.inference_id = i.inference_id
    WHERE qi.employee_class_quote_id = :quoteId
    ORDER BY i.created_date DESC
    LIMIT 1
    """, nativeQuery = true)
    Optional<Inference> getLastQuoteInference(@Param("quoteId") Long quoteId);

    @Query(value = """
    SELECT i.*
    FROM quote_inference qi
    JOIN inference i ON qi.inference_id = i.inference_id
    WHERE qi.employee_class_quote_id = :quoteId
    ORDER BY i.created_date ASC
    LIMIT 1
    """, nativeQuery = true)
    Optional<Inference> getFirstQuoteInference(@Param("quoteId") Long quoteId);

    default Optional<Inference> getFirstInference(Quote quote) {
        return getFirstQuoteInference(quote.getId());
    }

    default Optional<Inference> getLastInference(Quote quote) {
        return getLastQuoteInference(quote.getId());
    }
}
