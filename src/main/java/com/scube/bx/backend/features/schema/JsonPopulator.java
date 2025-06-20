package com.scube.bx.backend.features.schema;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.json.JSONObject;

public class JsonPopulator {
    private static final ObjectMapper  objectMapper = new ObjectMapper();

    public static JsonNode populateDefaults(JSONObject schemaJson, String jsonString) throws Exception {
        JsonNode inputJson = objectMapper.readTree(jsonString);

        return populateFieldsFromSchema(objectMapper, schemaJson.getJSONObject("properties"), inputJson);
    }

    private static JsonNode populateFieldsFromSchema(ObjectMapper objectMapper, JSONObject properties, JsonNode inputJson) {
        if (inputJson.isObject()) {
            ObjectNode outputJson = (ObjectNode) inputJson;

            for (String field : properties.keySet()) {
                JSONObject fieldSchema = properties.getJSONObject(field);

                // If the field is missing, populate it with default (if available)
                if (!outputJson.has(field)) {
                    if (fieldSchema.has("default")) {
                        outputJson.put(field, fieldSchema.get("default").toString());
                    } else if (fieldSchema.getString("type").equals("object")) {
                        // Recursively handle nested objects
                        outputJson.set(field, populateFieldsFromSchema(objectMapper, fieldSchema.getJSONObject("properties"), objectMapper.createObjectNode()));
                    }
                }
            }

            return outputJson;
        }

        return inputJson;
    }
}

