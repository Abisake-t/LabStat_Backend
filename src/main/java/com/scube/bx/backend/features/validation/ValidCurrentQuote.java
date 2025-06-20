package com.scube.bx.backend.features.validation;

import com.scube.bx.backend.db.entity.Quote;
import com.scube.bx.backend.features.comparator.quote.QuoteMetadata;
import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;

import java.lang.annotation.*;
import java.util.List;

@Documented
@Constraint(validatedBy = ValidCurrentQuote.CurrentQuoteValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidCurrentQuote {
    String message() default "If quoteType is CURRENT, fileMetadataList must include a 'booklet' and a 'bill'";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};

    class CurrentQuoteValidator implements ConstraintValidator<ValidCurrentQuote, QuoteMetadata> {

        @Override
        public boolean isValid(QuoteMetadata metadata, ConstraintValidatorContext context) {
            if (metadata == null || metadata.getQuoteType() != Quote.Type.CURRENT) {
                return true;
            }

            List<QuoteMetadata.QuoteFileMetadata> files = metadata.getFileMetadataList();
            if (files == null || files.isEmpty()) {
                return false;
            }

            boolean hasBooklet = files.stream()
                    .anyMatch(f -> "booklet".equalsIgnoreCase(f.getDocumentType()));
            boolean hasBill = files.stream()
                    .anyMatch(f -> "bill".equalsIgnoreCase(f.getDocumentType()));

            return hasBooklet && hasBill;
        }
    }
}
