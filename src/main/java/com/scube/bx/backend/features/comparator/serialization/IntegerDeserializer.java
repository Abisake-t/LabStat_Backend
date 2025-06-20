package com.scube.bx.backend.features.comparator.serialization;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

public class IntegerDeserializer extends JsonDeserializer<Integer> {

    @Override
    public Integer deserialize(JsonParser p, DeserializationContext ctxt) {
        try {
            String value = p.getText();
            // Remove non-numeric characters (e.g., $, ,)
            value = value.replaceAll("[^\\d]", "");
            return Integer.parseInt(value);
        } catch (Exception e) {
            return null;
        }
    }
}

