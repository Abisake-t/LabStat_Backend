package com.scube.bx.backend.features.document_storage;

import com.scube.client.document.generated.DocumentServiceConnection;
import com.scube.bx.backend.features.comparator.quote.CreateQuoteDTO;
import com.scube.bx.backend.features.comparator.quote.QuoteFile;
import com.scube.bx.backend.features.comparator.quote.QuoteMapper;
import com.scube.bx.backend.features.comparator.quote.QuoteMetadata;
import com.scube.document.dto.gen_dto.DocumentDto;
import com.scube.document.generated.FileUploadRequestDTO__QueryParams;
import com.scube.multi.tenant.annotations.BypassArchUnitAsyncTest;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.util.MultiValueMap;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentStorageService {
    private final DocumentServiceConnection documentServiceConnection;
    private final ThreadPoolTaskExecutor asyncExecutor;
    private final QuoteMapper quoteMapper;

    public UUID store(@NonNull MultipartFile file) {
        var params = new FileUploadRequestDTO__QueryParams().file(file);
        var result = documentServiceConnection.document().handleFileUploadAsync(params).block();
        if  (result == null) {
            throw new FileUploadException("Response from document service was null");
        }
        return result.getDocumentUUID();
    }

    public Resource download(@NonNull UUID documentUuid) {
        return documentServiceConnection.document().getFileAsync(documentUuid).block();
    }

    public List<DocumentDto> fetchMetadata(@NonNull List<UUID> documentUuids) {
        return documentServiceConnection.document().getMetadata(documentUuids);
    }

    public Mono<Resource> downloadZip(@NonNull Set<UUID> documentUuids) {
        return documentServiceConnection.document().downloadZipAsync(documentUuids);
    }

    public ParallelUploadResult parallelUpload(MultiValueMap<String, MultipartFile> quoteFiles,
                                               List<QuoteMetadata> quoteMetadata) {
        List<CreateQuoteDTO> quotes = quoteMapper.toCreateQuoteDTO(quoteFiles, quoteMetadata);

        return parallelUpload(quotes);
    }

    @BypassArchUnitAsyncTest
    public ParallelUploadResult parallelUpload(List<CreateQuoteDTO> quotes) {
        List<CreateQuoteDTO> updatedQuotes = quotes.stream()
                .filter(quote -> quote.getFiles() != null && !quote.getFiles().isEmpty())
                .map(quote -> {
                    List<CompletableFuture<QuoteFile>> updatedFilesFutures = quote.getFiles().stream()
                            .map(quoteFile -> CompletableFuture.supplyAsync(() -> storeQuoteFile(quoteFile)
                            , asyncExecutor))
                            .toList();

                    List<QuoteFile> updatedFiles = updatedFilesFutures.stream()
                            .map(CompletableFuture::join)
                            .toList();

                    return CreateQuoteDTO.builder()
                            .carrier(quote.getCarrier())
                            .quoteType(quote.getQuoteType())
                            .files(updatedFiles)
                            .build();
                })
                .toList();
        return new ParallelUploadResult(updatedQuotes);
    }

    private QuoteFile storeQuoteFile(QuoteFile quoteFile) {
        try {
            MultipartFile file = quoteFile.getFile();
            QuoteMetadata.QuoteFileMetadata metadata = quoteFile.getMetadata();

            UUID fileUuid = store(file);
            metadata.setDocumentStorageUuid(fileUuid);

            return QuoteFile.builder()
                    .file(file)
                    .metadata(metadata)
                    .other(quoteFile.getOther())
                    .build();
        } catch (Exception e) {
            log.error("Failed to store file: " + quoteFile.getFile().getOriginalFilename(), e);
            throw new FileUploadException(e);
        }
    }


    public class FileUploadException extends RuntimeException {
        public FileUploadException(String message) {
            super(message);
        }
        public FileUploadException(Throwable cause) {
            super(cause);
        }
    }
}
