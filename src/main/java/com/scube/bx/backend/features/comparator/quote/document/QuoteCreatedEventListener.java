package com.scube.bx.backend.features.comparator.quote.document;

import com.scube.bx.backend.db.entity.Quote;
import com.scube.bx.backend.features.comparator.quote.QuoteService;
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
public class QuoteCreatedEventListener extends FanoutListener<QuoteCreatedEventListener.QuoteCreatedEvent> {
    private final QuoteDocumentService quoteDocumentService;
    private final QuoteService quoteService;

    @Override
    public void consume(QuoteCreatedEvent event) {
        log.info("QuoteCreatedEventListener received for Quote: {}", event.quoteUuid());

        try {
            Quote quote = quoteService.findByUuidOrThrow(event.quoteUuid());

            quote.getDocuments().stream().forEach(quoteDocumentService::startOcr);
        } catch (Exception e) {
            log.error("Error in PlanCreatedEventListener.consume()", e);
            throw e;
        }
    }

    public record QuoteCreatedEvent(UUID quoteUuid) implements IRabbitFanoutSubscriber {}
}


