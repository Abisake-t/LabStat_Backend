package com.scube.bx.backend.features.comparator.serialization;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;

@Slf4j
public class BigDecimalDeserializer extends JsonDeserializer<BigDecimal> {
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
}

