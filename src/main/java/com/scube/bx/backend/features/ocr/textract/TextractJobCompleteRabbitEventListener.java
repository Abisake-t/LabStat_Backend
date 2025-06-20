package com.scube.bx.backend.features.ocr.textract;

import com.scube.ai.lib.ocr.aws.textract.sqs.TextractMessage;
import com.scube.bx.backend.features.ocr.OcrService;
import com.scube.rabbit.core.annotation.Concurrency;
import com.scube.rabbit.core.fanout.subscriber.FanoutListener;
import com.scube.rabbit.core.fanout.subscriber.IRabbitFanoutSubscriber;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import static com.scube.bx.backend.config.RabbitConcurrencyConfig.RABBIT_CONCURRENCY;
import static com.scube.bx.backend.features.comparator.util.LoggingUtil.logCurrentMethod;

@Component
@Slf4j
@AllArgsConstructor
@Concurrency(RABBIT_CONCURRENCY)
public class TextractJobCompleteRabbitEventListener extends FanoutListener<TextractJobCompleteRabbitEventListener.TextractJobCompleteRabbitEvent> {
    private final OcrService ocrService;

    @Override
    public void consume(TextractJobCompleteRabbitEvent event) {
        logCurrentMethod();

        try {
            ocrService.processOcr(event.textractMessage);
        } catch (Exception e) {
            log.error("Error in TextractJobCompleteRabbitEventListener.consume()", e);
            throw e;
        }
    }

    public record TextractJobCompleteRabbitEvent(TextractMessage textractMessage) implements IRabbitFanoutSubscriber {}
}
