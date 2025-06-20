package com.scube.bx.backend.features.comparator.study_plan;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import com.scube.bx.backend.features.validation.exceptions.BadRequestException;
import com.scube.bx.backend.features.document_storage.DocumentStorageService;
import com.scube.bx.backend.db.entity.Carrier;
import com.scube.bx.backend.db.entity.Quote;
import com.scube.bx.backend.db.entity.QuoteDocument;
import com.scube.bx.backend.db.repository.QuoteRepository;
import com.scube.bx.backend.features.comparator.carrier.CarrierService;
import com.scube.bx.backend.features.comparator.carrier.UpdateCarrierDTO;
import com.scube.bx.backend.features.comparator.quote.document.QuoteDocumentService;
import org.springframework.web.multipart.MultipartFile;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class StudyPlanService {
    private final DocumentStorageService documentStorageService;
    private final QuoteDocumentService quoteDocumentService;
    private final CarrierService carrierService;
    private final QuoteRepository quoteRepository;

    public void handleStudyPlanUpload(UUID studyUuid, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("File is required");
        }
        Carrier carrier = carrierService.put(new UpdateCarrierDTO(
                null,
                "default study plan",
                "Default carrier for study plan uploads.",
                null,
                null,
                null,
                null
        ));

        Quote quote = new Quote();
        quote.setCarrier(carrier);
        quote.setStatus(Quote.Status.ACCEPTED);
        quote.setQuoteType(Quote.Type.NEW);

        UUID documentStorageUuid = documentStorageService.store(file);

        QuoteDocument quoteDocument = new QuoteDocument();
        quoteDocument.setDocumentStorageUuid(documentStorageUuid);
        quoteDocument.setOriginalFileName(file.getOriginalFilename());

        quote.addDocument(quoteDocument);
        quoteRepository.save(quote);
        quoteDocumentService.startOcrAsync(quoteDocument);
    }
} 