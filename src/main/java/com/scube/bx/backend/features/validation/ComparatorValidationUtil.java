package com.scube.bx.backend.features.validation;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.scube.lib.misc.BeanUtils;
import jakarta.validation.*;
import lombok.SneakyThrows;
import lombok.experimental.UtilityClass;

import java.util.Set;

@UtilityClass
public final class ComparatorValidationUtil {
    private static final ObjectMapper objectMapper = BeanUtils.getBean(ObjectMapper.class);
    public static <T> void validateWithBeans(T t) {
        ValidatorFactory factory = BeanUtils.getBean(ValidatorFactory.class);
        Validator validator = factory.getValidator();
        Set<ConstraintViolation<T>> violations = validator.validate(t, new Class[0]);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
    }

    @SneakyThrows
    public static <T> T parse(String src, Class<T> clazz) {
        if (src == null) {
            src = "{}";
        }

        return objectMapper.readValue(src, clazz);
    }

    @SneakyThrows
    public static <T> T validateAndParse(String src, Class<T> clazz) {
        T parsedObject = parse(src, clazz);

        // Perform validation
        validateWithBeans(parsedObject);

        return parsedObject;
    }
}