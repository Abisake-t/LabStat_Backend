package com.scube.bx.backend.db.repository;

import com.scube.audit.auditable.repositories.AuditableEntityRepository;
import com.scube.bx.backend.db.entity.Ocr;
import com.scube.bx.backend.db.entity.Quote;
import com.scube.bx.backend.db.entity.QuoteDocument;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface QuoteDocumentRepository extends  AuditableEntityRepository<QuoteDocument, Long>  {
    int countByQuoteAndOcr_TextIsNotNull(Quote quote);

    default boolean isQuoteOCRComplete(QuoteDocument quoteDocument) {
        return countByQuoteAndOcr_TextIsNotNull(quoteDocument.getQuote()) == 0;
    }

    Optional<QuoteDocument> findByOcr(Ocr ocr);

    @Query("""
       SELECT COUNT(o)
       FROM Quote q
       JOIN q.documents qd
       JOIN qd.ocr o
       WHERE q.id = (
           SELECT q2.id
           FROM QuoteDocument qd2
           JOIN qd2.quote q2
           WHERE qd2.ocr.id = :ocrId
       )
       AND o.status != 'OCR_COMPLETE'
       """)
    int countIncompleteOcrByQuote(Long ocrId);

    default boolean isQuoteOCRComplete(Ocr ocr) {
        return countIncompleteOcrByQuote(ocr.getId()) == 0;
    }

    @Query("SELECT q FROM Quote q JOIN q.documents d WHERE d = :quoteDocument")
    Optional<Quote> findQuoteByQuoteDocument(@Param("quoteDocument") QuoteDocument quoteDocument);

}
