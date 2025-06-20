package com.scube.bx.backend.features.validation;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.networknt.schema.ValidationMessage;
import com.scube.bx.backend.features.comparator.employee_class.EmployeeClassCreateDTO;
import com.scube.bx.backend.features.comparator.employee_class.IEmployeeClassDTO;
import com.scube.bx.backend.features.comparator.quote.CreateQuoteDTO;
import com.scube.bx.backend.features.comparator.quote.QuoteMapper;
import com.scube.bx.backend.features.comparator.quote.QuoteMetadata;
import com.scube.bx.backend.features.schema.JsonSchemaService;
import com.scube.bx.backend.features.validation.exceptions.BadRequestException;
import com.scube.config_utils.app_property.utils.AppPropertyUtils;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.MultiValueMap;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

import static com.scube.lib.misc.validation.ValidatorUtil.validate;

@Service
@RequiredArgsConstructor
@Slf4j
public class ValidationService {
    private final JsonSchemaService jsonSchemaService;
    private final ObjectMapper objectMapper;
    private final QuoteMapper quoteMapper;

    public void validateRTQAndThrow(String rtq) {
        processValidationResultAndThrow(validateRTQ(rtq));
    }

    public Set<ValidationMessage> validateRTQ(String rtq) {
        var validationControl = AppPropertyUtils.get("validation.rtq");
        if (validationControl == null || !validationControl.equals("false")) {
            return jsonSchemaService.validate("rtqValidation", rtq);
        }
        return new HashSet<>();
    }

    @SneakyThrows
    public List<EmployeeClassCreateDTO> validateAndParseMultipleRTQs(String src) {
        List<EmployeeClassCreateDTO> employeeClassList = objectMapper.readValue(src, new TypeReference<>(){});

        validate(employeeClassList);

        Map<String, Set<ValidationMessage>> validationMessages = new HashMap<>();

        for (var ec : employeeClassList) {
            var result = validateRTQ(objectMapper.writeValueAsString(ec.getClassDetails()));

            if (toFlattenedString(result) != null) {
                validationMessages.put(ec.getName(), result);
            }
        }

        if (!validationMessages.isEmpty()) {
            throw new BadRequestException(objectMapper.writeValueAsString(validationMessages));
        }

        return employeeClassList;
    }

    @SneakyThrows
    public <T extends IEmployeeClassDTO> List<T> validateAndParseMultipleRTQs(String src, TypeReference<List<T>> typeRef) {
        List<T> parsedList = objectMapper.readValue(src, typeRef);

        validate(parsedList);

        Map<String, Set<ValidationMessage>> validationMessages = new HashMap<>();

        for (var ec : parsedList) {
            var result = validateRTQ(objectMapper.writeValueAsString(ec.getClassDetails()));

            if (toFlattenedString(result) != null) {
                validationMessages.put(ec.getName(), result);
            }
        }

        if (!validationMessages.isEmpty()) {
            throw new BadRequestException(objectMapper.writeValueAsString(validationMessages));
        }

        return parsedList;
    }

    public static String toFlattenedString(Set<ValidationMessage> validationMessages) {
        if (!validationMessages.isEmpty()) {
            return validationMessages.stream()
                    .map(ValidationMessage::getMessage)
                    .reduce((msg1, msg2) -> msg1 + "; " + msg2)
                    .orElse("Unknown validation error");
        }

        return null;
    }

    public static void processValidationResultAndThrow(Set<ValidationMessage> validationMessages) {
        String errorMessage = toFlattenedString(validationMessages);

        if (errorMessage != null) {
            throw new BadRequestException(errorMessage);
        }
    }

    @SneakyThrows
    public List<QuoteMetadata> validateAndParseQuoteFileMetadata(String metadataJson, MultiValueMap<String, MultipartFile> quotes) {
        if (metadataJson == null) {
            metadataJson = "[]";
        }
        List<QuoteMetadata> quoteMetadata = objectMapper.readValue(metadataJson, new TypeReference<>() {});

        ArrayList<String> errors = new ArrayList<>();

        for (var quote : quoteMetadata) {
            if (quotes.get(quote.getCarrier()) == null) {
                errors.add("No files found for carrier: " + quote.getCarrier());
            }
        }

        for (var quote : quotes.entrySet()) {
            if (quoteMetadata.stream().noneMatch(qm -> qm.getCarrier().equals(quote.getKey()))) {
                errors.add("No metadata found for carrier: " + quote.getKey());
            }
        }

        if (!errors.isEmpty()) {
            throw new BadRequestException(String.valueOf(errors));
        }

        quoteMetadata.forEach(f -> validate(f));

        return quoteMetadata;
    }

    @SneakyThrows
    public Optional<CreateQuoteDTO> validateAndParseQuoteFileMetadata(String currentQuoteMetadata, List<MultipartFile> currentQuote) {
        if (currentQuote == null && currentQuoteMetadata == null){
            return Optional.empty();
        }
        if (currentQuoteMetadata == null) {
            throw new BadRequestException("quoteMetadata is required.");
        } else if (currentQuote == null || currentQuote.isEmpty()) {
            throw new BadRequestException("quoteMetadata is required.");
        }

        QuoteMetadata metadata = objectMapper.readValue(currentQuoteMetadata, new TypeReference<>() {});

        validate(metadata);

        return Optional.of(quoteMapper.toCreateQuoteDTO(metadata, currentQuote));
    }
}
