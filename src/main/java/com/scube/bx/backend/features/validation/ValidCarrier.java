package com.scube.bx.backend.features.validation;

import com.scube.bx.backend.db.repository.CarrierRepository;
import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.annotation.*;

@Target({ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = {ValidCarrier.ValidCarrierValidator.class})
@Documented
public @interface ValidCarrier {
    String message() default "Invalid Carrier";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    @Component
    class ValidCarrierValidator implements ConstraintValidator<ValidCarrier, String> {

        @Autowired
        private CarrierRepository carrierRepository;

        @Override
        public boolean isValid(String value, ConstraintValidatorContext context) {
            if (value == null || value.trim().isEmpty()) {
                return true; // Let @NotBlank handle null/empty if needed
            }
            return carrierRepository.existsByName(value);
        }
    }
}
