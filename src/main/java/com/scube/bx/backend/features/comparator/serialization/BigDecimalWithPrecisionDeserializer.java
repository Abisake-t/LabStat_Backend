package com.scube.bx.backend.features.comparator.serialization;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.deser.ContextualDeserializer;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;


@NoArgsConstructor
@AllArgsConstructor
@Slf4j
public class BigDecimalWithPrecisionDeserializer extends JsonDeserializer<BigDecimal> implements ContextualDeserializer {

    private int precision = 2;

    public static String sanitize(String str) {
        if (str == null || str.isEmpty()) {
            return null;
        }
        return str.replaceAll("[^\\d.]", "");
    }

    @Override
    public BigDecimal deserialize(JsonParser p, DeserializationContext ctxt) {
        try {
            JsonNode node = p.getCodec().readTree(p);

            if (node.isNull() || node.asText().isEmpty()) {
                return null;
            }

            String text = node.asText().trim();

            String sanitizedText = sanitize(text);

            return new BigDecimal(sanitizedText);
        } catch (Exception e) {
            log.error("Error deserializing BigDecimal: {}", e);
            return null;
        }
    }

    @Override
    public JsonDeserializer<?> createContextual(DeserializationContext ctxt, BeanProperty property) throws JsonMappingException {
        JsonBigDecimalWithPrecision annotation = property.getAnnotation(JsonBigDecimalWithPrecision.class);
        if (annotation != null) {
            return new BigDecimalWithPrecisionDeserializer(annotation.precision());
        }
        return this;
    }
}
