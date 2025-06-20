package com.scube.bx.backend.features.comparator.quote;

import lombok.SneakyThrows;
import org.springframework.core.io.ByteArrayResource;

import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

public class CSVConverter {

    @SneakyThrows
    public static ByteArrayResource convertToCsv(Map<String, Serializable> map) {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        try (OutputStreamWriter writer = new OutputStreamWriter(outputStream)) {
            writeMapToCsv(map, writer);
        }

        return new ByteArrayResource(outputStream.toByteArray());
    }

    @SneakyThrows
    private static void writeMapToCsv(Map<String, Serializable> map, OutputStreamWriter writer) throws Exception {
        // Step 1: Flatten all entries in the map
        Map<String, Map<String, Object>> flattenedEntries = new HashMap<>();
        Set<String> allFields = new TreeSet<>(); // To ensure consistent ordering of rows

        for (Map.Entry<String, Serializable> entry : map.entrySet()) {
            Map<String, Object> flattened = new HashMap<>();
            flatten("", entry.getValue(), flattened);
            flattenedEntries.put(entry.getKey(), flattened);
            allFields.addAll(flattened.keySet());
        }

        // Step 2: Write CSV
        // Write header row
        writer.write(escapeCsv("Field Name")); // First column is the row headers
        for (String rootKey : map.keySet()) {
            writer.write("," + escapeCsv(rootKey));
        }
        writer.write("\n");

        // Write rows
        for (String field : allFields) {
            writer.write(escapeCsv(field)); // Row header (flattened field name)
            for (String rootKey : map.keySet()) {
                Object value = flattenedEntries.get(rootKey).get(field);
                writer.write("," + escapeCsv(value != null ? value.toString() : ""));
            }
            writer.write("\n");
        }

        writer.flush();
    }

    private static String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        // Escape the value by wrapping it in double quotes and escaping any existing double quotes
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            value = value.replace("\"", "\"\"");
            return "\"" + value + "\"";
        }
        return value;
    }


    private static void flatten(String parentKey, Object current, Map<String, Object> flattenedMap) {
        if (current instanceof Map) {
            Map<?, ?> currentMap = (Map<?, ?>) current;
            for (Map.Entry<?, ?> entry : currentMap.entrySet()) {
                String key = (parentKey.isEmpty() ? "" : parentKey + ".") + entry.getKey();
                flatten(key, entry.getValue(), flattenedMap);
            }
        } else if (current instanceof Iterable) {
            Iterable<?> currentList = (Iterable<?>) current;
            int index = 0;
            for (Object value : currentList) {
                String key = parentKey + "[" + index + "]";
                flatten(key, value, flattenedMap);
                index++;
            }
        } else {
            flattenedMap.put(parentKey, current);
        }
    }
}
