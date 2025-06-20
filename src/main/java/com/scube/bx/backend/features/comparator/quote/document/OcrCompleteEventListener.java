package com.scube.bx.backend.features.comparator.quote.document;

import com.scube.bx.backend.db.entity.Ocr;
import com.scube.bx.backend.features.ocr.OcrService;
import com.scube.rabbit.core.annotation.Concurrency;
import com.scube.rabbit.core.fanout.subscriber.FanoutListener;
import com.scube.rabbit.core.fanout.subscriber.IRabbitFanoutSubscriber;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import java.util.UUID;

import static com.scube.bx.backend.config.RabbitConcurrencyConfig.RABBIT_CONCURRENCY;
import static com.scube.bx.backend.features.comparator.util.LoggingUtil.logCurrentMethod;

@Component
@Slf4j
@AllArgsConstructor
@Concurrency(RABBIT_CONCURRENCY)
public class OcrCompleteEventListener extends FanoutListener<OcrCompleteEventListener.OcrCompleteEvent> implements ApplicationContextAware {
    private final QuoteDocumentService quoteDocumentService;
    private final OcrService ocrService;

    @Override
    public void consume(OcrCompleteEvent event) {
        logCurrentMethod();

        try {
            Ocr ocr = ocrService.findByUuid(event.ocrUuid()).orElseThrow();
            quoteDocumentService.completeOcr(ocr);
        } catch (Exception e) {
            log.error("Error in OcrCompleteEventListener.consume()", e);
            throw e;
        }
    }

    public record OcrCompleteEvent(UUID ocrUuid) implements IRabbitFanoutSubscriber {}
}

