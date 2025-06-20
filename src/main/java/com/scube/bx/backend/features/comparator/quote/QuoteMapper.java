package com.scube.bx.backend.features.comparator.quote;

import com.scube.bx.backend.db.entity.Quote;
import com.scube.bx.backend.features.comparator.carrier.CarrierMapper;
import com.scube.bx.backend.features.comparator.employee_class.EmployeeClassQuoteMapper;
import com.scube.bx.backend.features.validation.exceptions.BadRequestException;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.util.MultiValueMap;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Mapper(componentModel = "spring", uses = {CarrierMapper.class, EmployeeClassQuoteMapper.class})
public abstract class QuoteMapper {
    @Mapping(target = "exceptions", expression = "java(quote.getQuoteExceptions())")
    @Mapping(target = "employeeClasses", source = "employeeClassQuotes")
    @Mapping(target = "isComplete", expression = "java(quote.isComplete())")
    protected abstract QuoteDTOWithUIFields toQuoteDTOWithUIFields(Quote quote);
    public abstract List<QuoteDTOWithUIFields> toQuoteDTOWithUIFields(List<Quote> quotes);

    @Mapping(target = "exceptions", expression = "java(quote.getQuoteExceptions())")
    @Mapping(target = "employeeClasses", source = "employeeClassQuotes")
    protected abstract QuoteDTO toQuoteDTO(Quote quote);
    public abstract List<QuoteDTO> toQuoteDTO(List<Quote> quotes);

    public CreateQuoteDTO toCreateQuoteDTO(QuoteMetadata qm, List<MultipartFile> files) {
        return CreateQuoteDTO.builder()
                .quoteType(qm.getQuoteType())
                .carrier(qm.getCarrier())
                .files(files.stream().map(f -> buildQuoteFile(qm, f)).toList())
                .build();
    }

    public List<CreateQuoteDTO> toCreateQuoteDTO(MultiValueMap<String,
            MultipartFile> quoteFiles, List<QuoteMetadata> quoteMetadata) {
        return quoteMetadata.stream()
                .map(qm -> toCreateQuoteDTO(qm, quoteFiles.get(qm.getCarrier())))
                .toList();
    }

    public QuoteFile buildQuoteFile(QuoteMetadata qm, MultipartFile f) {
        var metadata = qm.getFileMetadataList() == null
                ? new QuoteMetadata.QuoteFileMetadata()
                : qm.getFileMetadataList().stream()
                        .filter(m -> m.getFileName().equals(f.getOriginalFilename()))
                        .findFirst()
                .orElseThrow(() -> new BadRequestException("No metadata found for file: " + f.getOriginalFilename()));


        return QuoteFile.builder()
                .file(f)
                .metadata(metadata)
                .build();
    }
}