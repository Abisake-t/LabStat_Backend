package com.scube.bx.backend.features.comparator.serialization;


import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@JacksonAnnotationsInside
@JsonDeserialize(using = BigDecimalWithPrecisionDeserializer.class)
@JsonSerialize(using = BigDecimalWithPrecisionSerializer.class)
public @interface JsonBigDecimalWithPrecision {
    int precision();
}
