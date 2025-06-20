package com.scube.bx.backend.features.comparator.quote;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.SneakyThrows;
import lombok.experimental.UtilityClass;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

@UtilityClass
public class JsonUtils {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static ObjectNode unflattenToObjectNode(Map<String, String> flatMap) {
        ObjectNode root = objectMapper.createObjectNode();

        for (Map.Entry<String, String> entry : flatMap.entrySet()) {
            String[] keys = entry.getKey().split("\\.");
            ObjectNode currentNode = root;

            for (int i = 0; i < keys.length - 1; i++) {
                String key = keys[i];
                if (!currentNode.has(key)) {
                    currentNode.set(key, objectMapper.createObjectNode());
                }
                currentNode = (ObjectNode) currentNode.get(key);
            }

            currentNode.put(keys[keys.length - 1], entry.getValue());
        }

        return root;
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Serializable> unflatten(Map<String, Serializable> flatMap) {
        Map<String, Serializable> root = new HashMap<>();

        for (Map.Entry<String, Serializable> entry : flatMap.entrySet()) {
            String[] keys = entry.getKey().split("\\.");
            Map<String, Serializable> currentMap = root;

            for (int i = 0; i < keys.length - 1; i++) {
                String key = keys[i];

                // If the key doesn't exist or isn't a Map, create a new map
                currentMap.putIfAbsent(key, new HashMap<>());
                if (!(currentMap.get(key) instanceof Map)) {
                    throw new IllegalArgumentException("Key conflict: " + key + " is not a map");
                }

                currentMap = (Map<String, Serializable>) currentMap.get(key);
            }

            // Add the final value
            currentMap.put(keys[keys.length - 1], entry.getValue());
        }

        return root;
    }

    /**
     Merges all entries from the {@code updates} map into the {@code original} map. <br><br>
     <ul>
     <li>If a key in {@code updates} does not exist in {@code original}, it is added.</li>
     <li>If a key exists in both and both values are instances of {@code Map}, the method merges them recursively.</li>
     <li>Otherwise, the value from {@code updates} overwrites the value in {@code original}.</li>
     </ul>
     @param original the base map to which updates will be applied
     @param updates the map containing new or updated values
     @return the modified {@code original} map after merging
     */
    public static Map<String, Serializable> merge(Map<String, Serializable> original, Map<String, Serializable> updates) {
        for (Map.Entry<String, Serializable> entry : updates.entrySet()) {
            String key = entry.getKey();
            Serializable updateValue = entry.getValue();

            if (updateValue instanceof Map && original.get(key) instanceof Map) {
                // Recursive merge for nested maps
                @SuppressWarnings("unchecked")
                Map<String, Serializable> originalNestedMap = (Map<String, Serializable>) original.get(key);
                @SuppressWarnings("unchecked")
                Map<String, Serializable> updateNestedMap = (Map<String, Serializable>) updateValue;
                original.put(key, (Serializable) merge(originalNestedMap, updateNestedMap));
            } else {
                // Overwrite or add the value
                original.put(key, updateValue);
            }
        }
        return original;
    }

    /**
     * Merges all entries from the {@code updates} map into the {@code original} map.
     * <ul>
     *     <li>If a key in {@code updates} does not exist in {@code original}, it is added.</li>
     *     <li>If a key exists in both and both values are instances of {@code Map}, the method merges them recursively.</li>
     *     <li>Otherwise, the value from {@code updates} overwrites the value in {@code original}, except when {@code updateValue} is null or empty String.</li>
     * </ul>
     *
     * @param original the base map to which updates will be applied
     * @param updates  the map containing new or updated values
     * @return the modified {@code original} map after merging
     */
    public static Map<String, Serializable> mergeNonEmptyOnly(Map<String, Serializable> original, Map<String, Serializable> updates) {
        for (Map.Entry<String, Serializable> entry : updates.entrySet()) {
            String key = entry.getKey();
            Serializable updateValue = entry.getValue();

            // Skip if the value is null or empty string
            if (shouldSkipUpdate(updateValue)) {
                continue;
            }

            if (updateValue instanceof Map && original.get(key) instanceof Map) {
                // Recursive merge for nested maps
                @SuppressWarnings("unchecked")
                Map<String, Serializable> originalNestedMap = (Map<String, Serializable>) original.get(key);
                @SuppressWarnings("unchecked")
                Map<String, Serializable> updateNestedMap = (Map<String, Serializable>) updateValue;

                original.put(key, (Serializable) merge(originalNestedMap, updateNestedMap));
            } else {
                // Overwrite or add the value
                original.put(key, updateValue);
            }
        }
        return original;
    }

    /**
     * Determines whether an updateValue should be skipped during the merge.
     *
     * @param value the candidate value for updating
     * @return true if {@code value} is null or an empty String; false otherwise
     */
    private static boolean shouldSkipUpdate(Serializable value) {
        if (value == null) {
            return true;
        }
        if (value instanceof String) {
            return ((String) value).isEmpty();
        }
        return false;
    }

    @SneakyThrows
    public static String prettyPrintJson(JsonNode jsonNode) {
        return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(jsonNode);
    }
}

