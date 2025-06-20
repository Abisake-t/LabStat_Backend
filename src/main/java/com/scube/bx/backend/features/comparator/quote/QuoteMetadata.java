package com.scube.bx.backend.features.comparator.quote;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.scube.bx.backend.db.entity.Quote;
import com.scube.bx.backend.features.validation.ValidCurrentQuote;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ValidCurrentQuote
public class QuoteMetadata {
    @NotEmpty
    private String carrier;
    @NotNull
    private Quote.Type quoteType;
    private List<QuoteMetadata.QuoteFileMetadata> fileMetadataList;

    @JsonAnyGetter
    private Map<String, Object> other;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class QuoteFileMetadata {
        @NotEmpty
        private String fileName;
        private String className;
        private String planName;
        private String documentType;
        @JsonIgnore
        private UUID documentStorageUuid;

        @JsonAnyGetter
        private Map<String, Object> other;
    }
}
