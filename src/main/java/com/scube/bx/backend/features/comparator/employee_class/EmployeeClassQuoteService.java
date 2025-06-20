package com.scube.bx.backend.features.comparator.employee_class;

import com.scube.audit.auditable.services.AuditableEntityService;
import com.scube.bx.backend.db.entity.EmployeeClass;
import com.scube.bx.backend.db.entity.EmployeeClassQuote;
import com.scube.bx.backend.db.entity.Plan;
import com.scube.bx.backend.db.entity.Quote;
import com.scube.bx.backend.db.repository.EmployeeClassQuoteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import static com.scube.bx.backend.features.comparator.quote.QuoteService.emptyResponseSchema;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeClassQuoteService extends AuditableEntityService<Long, EmployeeClassQuote, EmployeeClassQuoteRepository> {
    public void createEmployeeClassQuotes(Plan plan) {
        for ( EmployeeClass ec : plan.getEmployeeClasses()) {
            for (Quote quote : plan.getQuotes()) {
                createEmployeeClassQuote(ec, quote);
            }
        }
    }

    public EmployeeClassQuote createEmployeeClassQuote(EmployeeClass ec, Quote quote) {
        EmployeeClassQuote ecq = repository.getOrCreate(ec, quote);

        if (ecq.getId() == null) {
            ecq.setStatus(EmployeeClassQuote.Status.ACCEPTED);
            ecq.setQuoteDetails(emptyResponseSchema());
            ecq.setFormattedQuoteDetails(emptyResponseSchema());
            ecq.setEmployeeClass(ec);
            ecq.setQuote(quote);
        }

        return ecq;
    }
}
