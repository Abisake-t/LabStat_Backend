package com.scube.bx.backend.features.ui;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.scube.audit.auditable.services.AuditableEntityService;
import com.scube.bx.backend.db.entity.UIField;
import com.scube.bx.backend.db.repository.UIFieldRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mapstruct.Named;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;

import java.io.Serializable;
import java.util.*;
import java.util.stream.StreamSupport;

@Service
@RequiredArgsConstructor
@Slf4j
public class UIService extends AuditableEntityService<Long, UIField, UIFieldRepository> {
    private final UIMapper uiMapper;
    private final ObjectMapper objectMapper;

    public List<UIField> getAll() {
        return repository.findAll();
    }

    @CacheEvict(value = {"uiField"})
    public void cacheEvictAll() {}

    @Transactional
    public List<UIField> save(List<UIField> uiFields) {
        List<UIField> result = new ArrayList<>();

        for (UIField uiField : uiFields) {
            result.add(save(uiField));
        }

        return result;
    }

    public UIField put(UIFieldDTO uiField) {
        return repository.findByUuid(uiField.getUuid())
                .or(() -> repository.findByName(uiField.getName()))
                .map(existing -> {
                    return update(uiField, existing);
                })
                .orElseGet(() -> repository.save(uiMapper.toEntity(uiField)));
    }

    public List<UIField> put(List<UIFieldDTO> carriers) {
        return carriers.stream()
                .map(this::put)
                .toList();
    }

    private UIField update(UIFieldDTO uiField, UIField existing) {
        existing = uiMapper.update(uiField, existing);
        return repository.save(existing);
    }

    public UIField findByNameOrThrow(String name) {
        return repository.findByNameOrThrow(name);
    }

    @Named("mapEmployeeClassWithUIFields")
    public JsonNode mapEmployeeClassWithUIFields(Map<String, Serializable> quoteDetails) {
        JsonNode root = objectMapper.valueToTree(quoteDetails);
        if (log.isDebugEnabled()) {
            log.debug("Unmapped Node: {}", root.toPrettyString());
        }

        recursiveMapUIFields(root);
        if (log.isDebugEnabled()) {
            log.debug("Recursively mapping UI fields.");
            log.debug("Result: {}", root.toPrettyString());
        }

        recursiveConvertGroupFieldsToArrayNode(root);
        if (log.isDebugEnabled()) {
            log.debug("Converting UI Group Fields to ArrayNodes.");
            log.debug("Result: {}", root.toPrettyString());
        }

        recursivelySortJsonArrays(root);
        if (log.isDebugEnabled()) {
            log.debug("Sorting UI Field arrays by displayOrder.");
            log.debug("Result: {}", root.toPrettyString());
        }

        return root;
    }

    public void recursiveMapUIFields(JsonNode root) {
        if (root.isObject()) {
            Iterator<Map.Entry<String, JsonNode>> fields = root.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> field = fields.next();

                UIField uiField = repository.findByNameOrNull(field.getKey());

                if (uiField != null) {
                    if (!field.getValue().isObject() && !field.getValue().isArray()) {
                        ObjectNode objectNode = objectMapper.createObjectNode();
                        objectNode.set("value", field.getValue());
                        field.setValue(objectNode);
                    }
                    // Map the UIField to the current field in the JsonNode
                    mapUIField(uiField, field.getValue());

                    // Recursively process the subfields in the mapped JsonNode
                    if (field.getValue().isObject()) {
                        recursiveMapUIFields(field.getValue());
                    }
                } else if (field.getValue().isObject()) {
                    // If no UIField found, continue recursion for nested fields
                    recursiveMapUIFields(field.getValue());
                } else if (field.getValue().isArray()) {
                    for (JsonNode element : field.getValue()) {
                        recursiveMapUIFields(element);
                    }
                }
            }
        } else if (root.isArray()) {
            for (JsonNode element : root) {
                recursiveMapUIFields(element);
            }
        }
    }

    public void mapUIField(UIField uiField, JsonNode jsonNode) {
        if (jsonNode.isObject()) {
            ObjectNode objectNode = (ObjectNode) jsonNode;

            Map<String, Object> fieldsToBeAdded = new HashMap<>();

            if (uiField.getIsGroup() == true) {
                Group group = uiMapper.toGroup(uiField);

                fieldsToBeAdded = objectMapper.convertValue(group, Map.class);
            } else {
                Field field = uiMapper.toField(uiField);

                fieldsToBeAdded = objectMapper.convertValue(field, Map.class);
            }

            fieldsToBeAdded.forEach((key, value) -> {
                if (value instanceof JsonNode) {
                    objectNode.set(key, (JsonNode) value);
                } else {
                    objectNode.putPOJO(key, value);
                }
            });
        }
    }

    public void recursiveConvertGroupFieldsToArrayNode(JsonNode root) {
        if (root.isObject()) {
            ObjectNode objectNode = (ObjectNode) root;

            // Check if the current node is a group
            JsonNode group = objectNode.get("isGroup");
            if (group != null && group.asBoolean()) {
                // Convert group fields to an array
                convertObjectFieldsToArrayNode(objectNode);
            }

            // Iterate through fields and process recursively
            Iterator<Map.Entry<String, JsonNode>> fields = objectNode.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> field = fields.next();
                JsonNode value = field.getValue();

                if (value.isObject()) {
                    recursiveConvertGroupFieldsToArrayNode(value);
                } else if (value.isArray()) {
                    for (JsonNode element : value) {
                        recursiveConvertGroupFieldsToArrayNode(element);
                    }
                }
            }
        } else if (root.isArray()) {
            // Process each element in the array
            for (JsonNode element : root) {
                recursiveConvertGroupFieldsToArrayNode(element);
            }
        }
    }


    private void convertObjectFieldsToArrayNode(ObjectNode objectNode) {
        ArrayNode arrayNode = objectMapper.createArrayNode();

        List<String> keysToRemove = new ArrayList<>();

        Iterator<Map.Entry<String, JsonNode>> fields = objectNode.fields();
        while (fields.hasNext()) {
            Map.Entry<String, JsonNode> field = fields.next();

            if (field.getValue().isObject()) {
                arrayNode.add(field.getValue());
                keysToRemove.add(field.getKey());
            }
        }

        keysToRemove.forEach(objectNode::remove);
        objectNode.set("fields", arrayNode);
    }

    public static Map<String, Serializable> unwrapUiFields(Map<String, Serializable> input) {
        return (Map<String, Serializable>) (Map<?,?>) unwrapUiFieldsObj((Map<String, Object>) (Map<?,?>) input);
    }

    private static Map<String, Object> unwrapUiFieldsObj(Map<String, Object> input) {
        Map<String, Object> transformedMap = new LinkedHashMap<>();

        for (Map.Entry<String, Object> entry : input.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();

            if (value instanceof Map) {
                Map<String, Object> nestedMap = (Map<String, Object>) value;

                // Check if this is a field group that needs restructuring
                if (nestedMap.containsKey("fields") && nestedMap.get("fields") instanceof List) {
                    transformedMap.put(key, convertFieldsToMap((List<Map<String, Object>>) nestedMap.get("fields")));
                } else {
                    transformedMap.put(key, unwrapUiFieldsObj(nestedMap));
                }
            } else if (value instanceof List) {
                List<Object> processedList = new ArrayList<>();
                for (Object item : (List<?>) value) {
                    if (item instanceof Map) {
                        processedList.add(unwrapUiFieldsObj((Map<String, Object>) item));
                    } else {
                        processedList.add(item);
                    }
                }
                transformedMap.put(key, processedList);
            } else {
                transformedMap.put(key, value);
            }
        }

        return transformedMap;
    }

    private static Map<String, Object> convertFieldsToMap(List<Map<String, Object>> fields) {
        Map<String, Object> fieldMap = new LinkedHashMap<>();

        for (Map<String, Object> field : fields) {
            String fieldKey = field.containsKey("groupName") ? (String) field.get("groupName") : (String) field.get("name");
            Object fieldValue = field.get("value");

            // Recursively process subfields
            if (field.containsKey("fields") && field.get("fields") instanceof List) {
                fieldValue = convertFieldsToMap((List<Map<String, Object>>) field.get("fields"));
            }

            fieldMap.put(fieldKey, fieldValue);
        }

        return fieldMap;
    }

    public void recursivelySortJsonArrays(JsonNode node) {
        if (node.isObject()) {
            // Recursively process objects
            node.fields().forEachRemaining(entry -> recursivelySortJsonArrays(entry.getValue()));
        } else if (node.isArray()) {
            // Sort only if it's an array containing objects with "displayOrder"
            if (isSortableArray(node)) {
                sortArrayInPlace((ArrayNode) node);
            }

            // Recursively process array elements
            node.forEach(this::recursivelySortJsonArrays);
        }
    }

    private boolean isSortableArray(JsonNode arrayNode) {
        if (!arrayNode.isArray()) return false;
        for (JsonNode element : arrayNode) {
            if (element.isObject() && element.has("displayOrder")) {
                return true; // If at least one object has "displayOrder", sort the array
            }
        }
        return false;
    }

    private void sortArrayInPlace(ArrayNode arrayNode) {
        List<JsonNode> sortedList = StreamSupport.stream(arrayNode.spliterator(), false)
                .sorted(Comparator.comparingInt(n -> {
                    JsonNode displayOrderNode = n.get("displayOrder");
                    if (displayOrderNode == null || displayOrderNode.isNull()) {
                        log.error("Missing displayOrder in node: {}", n.toPrettyString());
                        return Integer.MAX_VALUE; // push nulls to the end
                    }
                    try {
                        return Integer.parseInt(displayOrderNode.asText());
                    } catch (NumberFormatException e) {
                        log.error("Invalid displayOrder in node: {}", n.toPrettyString());
                        return Integer.MAX_VALUE; // push non-numbers to the end
                    }
                }))
                .toList();

        arrayNode.removeAll();
        arrayNode.addAll(sortedList);
    }
}
