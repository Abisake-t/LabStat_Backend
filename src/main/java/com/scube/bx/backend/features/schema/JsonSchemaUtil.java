package com.scube.bx.backend.features.schema;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.NullNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.experimental.UtilityClass;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

import static com.scube.lib.misc.BeanUtils.getBean;

@UtilityClass
public class JsonSchemaUtil {
    private static JsonSchemaService jsonSchemaService = getBean(JsonSchemaService.class);
    private static ObjectMapper objectMapper = new ObjectMapper();

    public static String getDereferencedSchema(String schemaName) {
        return jsonSchemaService.getDereferencedSchema(schemaName);
    }

    public static JsonNode generateEmptyInstance(JsonNode schema) {
        if (schema.has("type")) {
            switch (schema.get("type").asText()) {
                case "object":
                    ObjectNode objectNode = objectMapper.createObjectNode();
                    if (schema.has("properties")) {
                        schema.get("properties").fields().forEachRemaining(entry ->
                                objectNode.set(entry.getKey(), generateEmptyInstance(entry.getValue()))
                        );
                    }
                    return objectNode;
                case "array":
                    return objectMapper.createArrayNode();
                case "string":
                    return NullNode.getInstance();
                case "integer":
                case "number":
                    return NullNode.getInstance();
                case "boolean":
                    return NullNode.getInstance();
            }
        }
        return NullNode.getInstance();
    }

    public static JsonNode generateEmptyInstance(String schemaName) {
        return jsonSchemaService.getEmptySchemaInstance(schemaName);
    }

    public static Map<String, Serializable> generateEmptyMapInstance(String jsonSchemaName) {
        JsonNode instance =  generateEmptyInstance(jsonSchemaName);
        Map<String, JsonNode> fieldsMap = new HashMap<>();
        instance.fields().forEachRemaining(entry -> {
            var value = entry.getValue();
            //default boolean show fields to true
            if (value.has("show") && value.get("show").isNull()) {
                ((ObjectNode) value).put("show", true);
            }
            fieldsMap.put(entry.getKey(), value);
        });
        return (Map<String, Serializable>) (Map<?,?>) fieldsMap;
    }
}
