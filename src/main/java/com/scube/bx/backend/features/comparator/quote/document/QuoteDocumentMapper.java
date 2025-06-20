package com.scube.bx.backend.features.comparator.quote.document;

import com.scube.bx.backend.db.entity.QuoteDocument;
import com.scube.bx.backend.db.mapper.IgnoreAuditableFields;
import com.scube.bx.backend.features.comparator.carrier.CarrierMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", uses={CarrierMapper.class})
public abstract class QuoteDocumentMapper {
    protected abstract QuoteDocumentDTO toQuoteDocumentDTO(QuoteDocument source);
    public abstract List<QuoteDocumentDTO> toQuoteDocumentDTOList(List<QuoteDocument> source);

    @IgnoreAuditableFields
    @Mapping(target = "quote", ignore = true)
    @Mapping(target = "ocr", ignore = true)
    protected abstract QuoteDocument toQuoteDocument(QuoteDocumentDTO target);
    protected abstract List<QuoteDocument> toQuoteDocumentEntityList(List<QuoteDocumentDTO> source);
}