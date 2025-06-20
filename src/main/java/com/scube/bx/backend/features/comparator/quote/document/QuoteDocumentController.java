package com.scube.bx.backend.features.comparator.quote.document;

import com.scube.bx.backend.db.entity.QuoteDocument;
import com.scube.bx.backend.features.permissions.Permissions;
import jakarta.annotation.security.RolesAllowed;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("quote/document")
@Slf4j
@Validated
@RequiredArgsConstructor
public class QuoteDocumentController {
    private final QuoteDocumentService quoteDocumentService;
    private final QuoteDocumentMapper quoteDocumentMapper;

    @GetMapping("/{quoteDocumentUuid}")
    @ResponseStatus(HttpStatus.OK)
    @RolesAllowed(Permissions.QuoteDocument.GET)
    public QuoteDocumentDTO get(@PathVariable UUID quoteDocumentUuid) {
        return quoteDocumentMapper.toQuoteDocumentDTO(quoteDocumentService.findByUuidOrThrow(quoteDocumentUuid));
    }

    @GetMapping("/{quoteDocumentUuid}/ocr")
    @ResponseStatus(HttpStatus.OK)
    @RolesAllowed(Permissions.QuoteDocument.OCR)
    public void ocr(@PathVariable UUID quoteDocumentUuid) {
        QuoteDocument quoteDocument  = quoteDocumentService.findByUuidOrThrow(quoteDocumentUuid);
        quoteDocumentService.startOcrAsync(quoteDocument);
    }
}