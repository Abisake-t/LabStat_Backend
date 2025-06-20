package com.scube.bx.backend.features.document_storage;

import com.scube.bx.backend.features.comparator.quote.CreateQuoteDTO;

import java.util.List;

public record ParallelUploadResult(List<CreateQuoteDTO> quotes) {
}
