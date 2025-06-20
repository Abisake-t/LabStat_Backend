package com.scube.bx.backend.features.comparator.quote.document;

import com.scube.bx.backend.db.entity.Plan;
import com.scube.bx.backend.db.entity.QuoteDocument;
import com.scube.bx.backend.features.comparator.plan.PlanService;
import com.scube.rabbit.core.annotation.Concurrency;
import com.scube.rabbit.core.fanout.subscriber.FanoutListener;
import com.scube.rabbit.core.fanout.subscriber.IRabbitFanoutSubscriber;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

import static com.scube.bx.backend.config.RabbitConcurrencyConfig.RABBIT_CONCURRENCY;

@Component
@Slf4j
@AllArgsConstructor
@Concurrency(RABBIT_CONCURRENCY)
public class PlanCreatedEventListener extends FanoutListener<PlanCreatedEventListener.PlanCreatedEvent> {
    private final QuoteDocumentService quoteDocumentService;
    private final PlanService planService;

    @Override
    public void consume(PlanCreatedEvent event) {
        log.info("PlanCreatedEventListener received for Plan: {}", event.planUuid());

        try {
            Plan plan = planService.findByUuidOrThrow(event.planUuid());

            List<QuoteDocument> documents =
                    plan.getQuotes().stream()
                            .flatMap(quote -> quote.getDocuments().stream())
                            .toList();

            documents.stream().forEach(quoteDocumentService::startOcr);
        } catch (Exception e) {
            log.error("Error in PlanCreatedEventListener.consume()", e);
            throw e;
        }
    }

    public record PlanCreatedEvent(UUID planUuid) implements IRabbitFanoutSubscriber {}
}


