package com.scube.bx.backend.features.comparator.serialization;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.ContextualSerializer;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;

@NoArgsConstructor
@AllArgsConstructor
public class BigDecimalWithPrecisionSerializer extends JsonSerializer<BigDecimal> implements ContextualSerializer {

    private int precision = 2;

    @Override
    public void serialize(BigDecimal value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        if (value != null) {
            BigDecimal roundedValue = value.setScale(precision, RoundingMode.HALF_UP);
            gen.writeNumber(roundedValue);
        }
    }

    @Override
    public JsonSerializer<?> createContextual(SerializerProvider serializers, BeanProperty property) {
        JsonBigDecimalWithPrecision annotation = property.getAnnotation(JsonBigDecimalWithPrecision.class);
        if (annotation != null) {
            return new BigDecimalWithPrecisionSerializer(annotation.precision());
        }
        return this;
    }
}
