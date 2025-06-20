package com.scube.bx.backend.features.comparator.quote;

import com.scube.bx.backend.db.entity.Quote;
import com.scube.bx.backend.features.comparator.quote.document.QuoteDocumentDTO;

import java.math.BigDecimal;
import java.util.List;

public interface IQuoteDto {
    QuoteDTOWithUIFields.QuoteCarrierDTO getCarrier();
    List<QuoteDocumentDTO> getDocuments();
    Quote.Status getStatus();
    List<String> getExceptions();
    boolean isComplete();
    Quote.Type getQuoteType();
    Integer getDisplayOrder();
    BigDecimal totalMonthlyPremiums();
}

