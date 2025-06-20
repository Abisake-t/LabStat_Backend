package com.scube.bx.backend.features.ocr;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.scube.ai.lib.ocr.aws.textract.TextractOCRService;
import com.scube.ai.lib.ocr.aws.textract.sqs.TextractMessage;
import com.scube.audit.auditable.services.AuditableEntityService;
import com.scube.bx.backend.db.entity.Ocr;
import com.scube.bx.backend.db.repository.OcrRepository;
import com.scube.rabbit.core.AmqpGateway;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

import static com.scube.bx.backend.features.comparator.util.LoggingUtil.logCurrentMethod;

@Slf4j
@Service
@RequiredArgsConstructor
public class OcrService extends AuditableEntityService<Long, Ocr, OcrRepository>  {
    private final OcrMapper ocrMapper;
    private final TextractOCRService textractOCRService;
    private static final ObjectMapper objectMapper = new ObjectMapper();
    private final AmqpGateway amqpGateway;

    public Ocr createOcr(String jobId) {
        Ocr ocr = new Ocr();
        ocr.setJobId(jobId);
        ocr.setStatus(Ocr.Status.OCR_STARTED);
        ocr.setProvider("textract");
        return save(ocr);
    }

    public void processOcr(TextractMessage textractMessage) {
        logCurrentMethod();

        Optional<Ocr> optional = repository.findByJobId(textractMessage.getJobId());

        if (optional.isEmpty()) {
            log.error("Ocr with jobId {} not found", textractMessage.getJobId());
            return;
        }

        Ocr ocr = optional.get();

        if (ocr.isComplete()) {
            log.warn("Ocr with jobId {} is already complete", textractMessage.getJobId());
            return;
        }

        try {
            ocr = completeOcr(textractMessage, ocr);
        } catch (Exception e) {
            log.error("Failed to parse textract message", e);
            ocr = failOcr(e.getLocalizedMessage(), ocr);
        }

        amqpGateway.publish(new OcrCompleteEvent(ocr.getUuid()));
    }

    private Ocr failOcr(String exceptionMessage, Ocr ocr) {
        ocr.setStatus(Ocr.Status.OCR_FAILED);
        ocr.setExceptionDetails(exceptionMessage);
        return save(ocr);
    }

    private Ocr completeOcr(TextractMessage textractMessage, Ocr ocr) {
        ocr.setPayload(objectMapper.convertValue(textractMessage, Map.class));
        ocr.setText(getOcrText(textractMessage));
        ocr.setStatus(Ocr.Status.OCR_COMPLETE);
        return save(ocr);
    }

    private String getOcrText(TextractMessage textractMessage) {
        return textractOCRService.getRawDocumentTextOutput(textractMessage.getJobId());
    }
}