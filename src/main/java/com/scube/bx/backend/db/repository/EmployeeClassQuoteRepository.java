package com.scube.bx.backend.db.repository;

import com.scube.audit.auditable.repositories.AuditableEntityRepository;
import com.scube.bx.backend.db.entity.EmployeeClass;
import com.scube.bx.backend.db.entity.EmployeeClassQuote;
import com.scube.bx.backend.db.entity.Quote;

import java.util.Optional;

public interface EmployeeClassQuoteRepository extends  AuditableEntityRepository<EmployeeClassQuote, Long>  {
    Optional<EmployeeClassQuote> findByEmployeeClassIdAndQuoteId(Long employeeClassId, Long quoteId);

    default EmployeeClassQuote getOrCreate(EmployeeClass employeeClass, Quote quote) {
        return findByEmployeeClassIdAndQuoteId(
                        employeeClass.getId(), quote.getId())
                .orElseGet(() -> new EmployeeClassQuote(employeeClass, quote));
    }
}
