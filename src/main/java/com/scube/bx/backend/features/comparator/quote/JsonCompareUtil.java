package com.scube.bx.backend.features.comparator.quote;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.experimental.UtilityClass;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@UtilityClass
public class JsonCompareUtil {
    public static Map<String, Map<String, Double>> filterOutMatchingFields(Map<String, Map<String, Double>> input) {
        return input.entrySet()
                .stream()
                .filter(entry -> entry.getValue().size() > 1) // Retain entries where inner map has more than one entry
                .collect(Collectors.toMap(
                        Map.Entry::getKey,   // Retain the key
                        Map.Entry::getValue // Retain the value
                ));
    }

    public Map<String, Map<String, Double>> compareJsonFields(List<JsonNode> jsonNodes) {
        Map<String, Map<String, Integer>> fieldValueCounts = new HashMap<>();
        int totalJsons = jsonNodes.size();

        // Iterate through each JSON and collect field values
        for (JsonNode jsonNode : jsonNodes) {
            collectFieldValues(jsonNode, "", fieldValueCounts);
        }

        // Compute percentages and build the result map
        Map<String, Map<String, Double>> result = new HashMap<>();
        fieldValueCounts.forEach((fieldName, valueCounts) -> {
            Map<String, Double> valuePercentages = new HashMap<>();
            valueCounts.forEach((value, count) -> {
                double percentage = (count / (double) totalJsons) * 100;
                valuePercentages.put(value, percentage);
            });
            result.put(fieldName, valuePercentages);
        });

        return result;
    }

    private void collectFieldValues(JsonNode node, String path, Map<String, Map<String, Integer>> fieldValueCounts) {
        if (node.isValueNode()) {
            // Scalar value: Add to fieldValueCounts
            String value = node.asText();
            fieldValueCounts
                    .computeIfAbsent(path, k -> new HashMap<>())
                    .merge(value, 1, Integer::sum);
        } else if (node.isObject()) {
            // Object: Recursively process each field
            node.fieldNames().forEachRemaining(fieldName ->
                    collectFieldValues(node.get(fieldName), path.isEmpty() ? fieldName : path + "." + fieldName, fieldValueCounts)
            );
        } else if (node.isArray()) {
            // Array: Treat as a value and use its string representation
            String value = node.toString();
            fieldValueCounts
                    .computeIfAbsent(path, k -> new HashMap<>())
                    .merge(value, 1, Integer::sum);
        }
    }
}
