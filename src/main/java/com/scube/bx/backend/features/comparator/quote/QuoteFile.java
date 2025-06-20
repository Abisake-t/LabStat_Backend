package com.scube.bx.backend.features.comparator.quote;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class QuoteFile {
    private MultipartFile file;
    private QuoteMetadata.QuoteFileMetadata metadata;

    @JsonAnyGetter
    private Map<String, Object> other;
}
