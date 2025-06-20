package com.scube.bx.backend.features.comparator.quote;

import com.scube.bx.backend.db.entity.Quote;
import jakarta.validation.constraints.NotEmpty;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class CreateQuoteDTO {
    @NotEmpty
    private String carrier;
    private Quote.Type quoteType;
    private List<QuoteFile> files;
}
