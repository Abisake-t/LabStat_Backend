package com.scube.bx.backend.features.comparator.quote.document;

import com.scube.bx.backend.db.entity.QuoteDocument;
import com.scube.rabbit.core.annotation.Concurrency;
import com.scube.rabbit.core.fanout.subscriber.FanoutListener;
import com.scube.rabbit.core.fanout.subscriber.IRabbitFanoutSubscriber;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

import static com.scube.bx.backend.config.RabbitConcurrencyConfig.RABBIT_CONCURRENCY;

@Component
@Slf4j
@AllArgsConstructor
@Concurrency(RABBIT_CONCURRENCY)
public class QuoteDocumentCreatedEventListener extends FanoutListener<QuoteDocumentCreatedEventListener.QuoteDocumentCreatedEvent> {
    private final QuoteDocumentService quoteDocumentService;

    @Override
    public void consume(QuoteDocumentCreatedEvent event) {
        log.info("QuoteDocumentCreatedEventListener received for Quote: {}", event.quoteDocumentUuid());

        try {
            QuoteDocument quoteDocument = quoteDocumentService.findByUuidOrThrow(event.quoteDocumentUuid());

            quoteDocumentService.startOcr(quoteDocument);
        } catch (Exception e) {
            log.error("Error in PlanCreatedEventListener.consume()", e);
            throw e;
        }
    }

    public record QuoteDocumentCreatedEvent(UUID quoteDocumentUuid) implements IRabbitFanoutSubscriber {}
}


