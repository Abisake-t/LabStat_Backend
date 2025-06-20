package com.scube.bx.backend.features.comparator.util;

import com.scube.bx.backend.db.entity.Quote;
import com.scube.bx.backend.features.comparator.quote.IQuoteDto;
import com.scube.bx.backend.features.comparator.quote.QuoteDTOWithUIFields;
import com.scube.bx.backend.features.comparator.quote.document.QuoteDocumentDTO;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class QuoteComparatorTest {

    static class QuoteStub implements IQuoteDto {
        private final BigDecimal totalMonthlyPremiums;

        public QuoteStub(BigDecimal totalMonthlyPremiums) {
            this.totalMonthlyPremiums = totalMonthlyPremiums;
        }

        @Override
        public BigDecimal totalMonthlyPremiums() {
            return totalMonthlyPremiums;
        }

        // other methods can throw UnsupportedOperationException for this test
        @Override public QuoteDTOWithUIFields.QuoteCarrierDTO getCarrier() { throw new UnsupportedOperationException(); }

        @Override
        public List<QuoteDocumentDTO> getDocuments() {
            return List.of();
        }

        @Override public Quote.Status getStatus() { throw new UnsupportedOperationException(); }
        @Override public List<String> getExceptions() { throw new UnsupportedOperationException(); }
        @Override public boolean isComplete() { throw new UnsupportedOperationException(); }
        @Override public Quote.Type getQuoteType() { throw new UnsupportedOperationException(); }
        @Override public Integer getDisplayOrder() { throw new UnsupportedOperationException(); }
    }

    @Test
    void testHighestPriceFirstComparator_withNullsLast() {
        QuoteStub q1 = new QuoteStub(new BigDecimal("200.00"));
        QuoteStub q2 = new QuoteStub(null);
        QuoteStub q3 = new QuoteStub(new BigDecimal("500.00"));
        QuoteStub q4 = new QuoteStub(new BigDecimal("300.00"));

        List<IQuoteDto> quotes = Arrays.asList(q1, q2, q3, q4);
        quotes.sort(ComparatorUtil.highestPriceFirstComparator);

        assertEquals(new BigDecimal("500.00"), quotes.get(0).totalMonthlyPremiums());
        assertEquals(new BigDecimal("300.00"), quotes.get(1).totalMonthlyPremiums());
        assertEquals(new BigDecimal("200.00"), quotes.get(2).totalMonthlyPremiums());
        assertNull(quotes.get(3).totalMonthlyPremiums());
    }

    @Test
    void testLowestPriceFirstComparator_withNullsLast() {
        QuoteStub q1 = new QuoteStub(new BigDecimal("200.00"));
        QuoteStub q2 = new QuoteStub(null);
        QuoteStub q3 = new QuoteStub(new BigDecimal("500.00"));
        QuoteStub q4 = new QuoteStub(new BigDecimal("300.00"));

        List<IQuoteDto> quotes = Arrays.asList(q1, q2, q3, q4);
        quotes.sort(ComparatorUtil.lowestPriceFirstComparator);

        assertEquals(new BigDecimal("200.00"), quotes.get(0).totalMonthlyPremiums());
        assertEquals(new BigDecimal("300.00"), quotes.get(1).totalMonthlyPremiums());
        assertEquals(new BigDecimal("500.00"), quotes.get(2).totalMonthlyPremiums());
        assertNull(quotes.get(3).totalMonthlyPremiums());
    }
}
