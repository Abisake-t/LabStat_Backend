package com.scube.bx.backend.features.comparator.quote.document;

import com.scube.ai.lib.ocr.aws.textract.DetectDocumentRequest;
import com.scube.ai.lib.ocr.aws.textract.TextractOCRService;
import com.scube.audit.auditable.services.AuditableEntityService;
import com.scube.auth.library.ITokenService;
import com.scube.bx.backend.db.entity.Ocr;
import com.scube.bx.backend.db.entity.Quote;
import com.scube.bx.backend.db.entity.QuoteDocument;
import com.scube.bx.backend.db.repository.QuoteDocumentRepository;
import com.scube.bx.backend.features.comparator.quote.QuoteService;
import com.scube.bx.backend.features.ocr.OcrService;
import com.scube.config_utils.app_property.utils.AppPropertyUtils;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Optional;

import static com.scube.bx.backend.features.comparator.util.LoggingUtil.logCurrentMethod;

@Service
@Slf4j
@RequiredArgsConstructor
public class QuoteDocumentService extends AuditableEntityService<Long, QuoteDocument, QuoteDocumentRepository> {
    private final TextractOCRService textractOCRService;
    private final QuoteService quoteService;
    private final ITokenService tokenService;
    private final OcrService ocrService;
    private final String currentEnvironment;

    @Async
    public void startOcrAsync(QuoteDocument quoteDocument) {
        startOcr(quoteDocument);
    }

    public void startOcr(QuoteDocument quoteDocument) {
        logCurrentMethod();
        try {
            Ocr ocr = startTextractOcr(quoteDocument);
            quoteDocument.setOcr(ocr);
            quoteDocument.getQuote().setStatus(Quote.Status.OCR_STARTED);
            if (quoteDocument.getQuote().getOcrStartTs() == null) {
                quoteDocument.getQuote().setOcrStartTs(ocr.getCreatedDate());
            }
            repository.save(quoteDocument);
        } catch (Exception e) {
            log.error("OCR Failed", e);
            quoteDocument.getQuote().setStatus(Quote.Status.OCR_FAILED);
            repository.save(quoteDocument);
        }
    }

    @SneakyThrows
    private Ocr startTextractOcr(QuoteDocument quoteDocument) {
        String tenant = (String) tokenService.getLoggedInUserInfo().get("active_tenant");

        DetectDocumentRequest detectDocumentRequest = new DetectDocumentRequest(
                getBucketName(),
                getBucketPath(),
                quoteDocument.getDocumentStorageUuid().toString(),
                tenant
        );
        String jobId = textractOCRService.startDetectDocumentTextAsyncAndOutputToSNSTopic(detectDocumentRequest);

        log.info("Textract Job Created");
        log.info("JobId: {}", jobId);

        return ocrService.createOcr(jobId);
    }

    public void completeOcr(Ocr ocr) {
        logCurrentMethod();
        Optional<QuoteDocument> quoteDocument = repository.findByOcr(ocr);

        if (quoteDocument.isPresent()) {
            Quote quote = quoteDocument.get().getQuote();

            if (quote.isAllQuoteDocumentsOcrComplete()) {
                quoteService.completeOcr(quote);
            }
        }
    }

    public String getBucketName() {
        return AppPropertyUtils.get("aws.s3.bucket");
    }

    public String getBucketPath() {
        return currentEnvironment + "/" + AppPropertyUtils.get("aws.s3.storagePath");
    }
}
