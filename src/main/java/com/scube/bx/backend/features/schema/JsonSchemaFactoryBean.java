package com.scube.bx.backend.features.schema;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.networknt.schema.InputFormat;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SchemaValidatorsConfig;
import com.networknt.schema.SpecVersion;
import lombok.Getter;

import java.io.IOException;
import java.net.URI;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;


public class JsonSchemaFactoryBean {
    private final ObjectMapper objectMapper;
    private final Map<String, String> schemas;
    @Getter
    private final JsonSchemaFactory factory;

    public JsonSchemaFactoryBean(Map<String, String> schemas) {
        this.objectMapper = new ObjectMapper();
        this.schemas = schemas;
        this.factory = JsonSchemaFactory
                .getInstance(SpecVersion.VersionFlag.V202012, builder -> builder
                        .schemaLoaders(schemaLoaders -> schemaLoaders.schemas(schemas))
                );
    }

    public com.networknt.schema.JsonSchema getSchema(String schema) {
        SchemaValidatorsConfig config = SchemaValidatorsConfig.builder().build();
        return factory.getSchema(schema, InputFormat.JSON, config);
    }

    public String getDereferencedSchema(String schema) throws IOException {
        JsonNode result = dereferenceSchema(getSchema(schema).getSchemaNode());
        return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(result);
    }

    private JsonNode dereferenceSchema(JsonNode schemaNode) throws IOException {
        // Get the schema's $id if present
        String currentSchemaId = null;
        if (schemaNode.has("$id")) {
            currentSchemaId = schemaNode.get("$id").asText();
        }

        return dereferenceSchemaRecursive(schemaNode, schemaNode, currentSchemaId, new HashSet<>());
    }

    private JsonNode dereferenceSchemaRecursive(JsonNode schemaNode, JsonNode rootSchemaNode, String currentSchemaId, Set<String> seenRefs) throws IOException {
        if (schemaNode.isObject()) {
            ObjectNode objectNode = (ObjectNode) schemaNode;

            // If the object node contains $ref, replace it with the referenced schema
            if (objectNode.has("$ref")) {
                String ref = objectNode.get("$ref").asText();

                // Avoid infinite recursion in case of circular references
                if (seenRefs.contains(ref)) {
                    throw new IllegalArgumentException("Circular reference detected for ref: " + ref);
                }
                seenRefs.add(ref);

                JsonNode referencedSchemaNode = resolveRef(ref, rootSchemaNode, currentSchemaId);

                // Determine the new currentSchemaId and rootSchemaNode if necessary
                String newCurrentSchemaId = currentSchemaId;
                JsonNode newRootSchemaNode = rootSchemaNode;

                if (!ref.startsWith("#")) {
                    // For external references, update currentSchemaId and rootSchemaNode
                    URI refUri = URI.create(ref);
                    if (!refUri.isAbsolute()) {
                        URI currentSchemaUri = URI.create(currentSchemaId);
                        refUri = currentSchemaUri.resolve(refUri);
                    }
                    newCurrentSchemaId = refUri.toString().split("#")[0];

                    // Load the new root schema node
                    String referencedSchemaContent = schemas.get(newCurrentSchemaId);
                    if (referencedSchemaContent == null) {
                        throw new IllegalArgumentException("Referenced schema not found for ref: " + newCurrentSchemaId);
                    }
                    newRootSchemaNode = objectMapper.readTree(referencedSchemaContent);
                }

                // Recursively resolve the referenced schema with the new currentSchemaId and rootSchemaNode
                JsonNode resolvedReferencedSchemaNode = dereferenceSchemaRecursive(
                        referencedSchemaNode, newRootSchemaNode, newCurrentSchemaId, seenRefs);

                // Remove $ref from the current node and merge the resolved referenced schema
                objectNode.remove("$ref");
                objectNode.setAll((ObjectNode) resolvedReferencedSchemaNode);

                // Remove ref from seenRefs after processing
                seenRefs.remove(ref);

            } else {
                // Recursively process all fields
                Iterator<Map.Entry<String, JsonNode>> fields = objectNode.fields();
                while (fields.hasNext()) {
                    Map.Entry<String, JsonNode> field = fields.next();
                    JsonNode childNode = field.getValue();
                    JsonNode resolvedChildNode = dereferenceSchemaRecursive(
                            childNode, rootSchemaNode, currentSchemaId, seenRefs);
                    field.setValue(resolvedChildNode);
                }
            }
        } else if (schemaNode.isArray()) {
            // Process each element in the array
            for (int i = 0; i < schemaNode.size(); i++) {
                JsonNode childNode = schemaNode.get(i);
                JsonNode resolvedChildNode = dereferenceSchemaRecursive(
                        childNode, rootSchemaNode, currentSchemaId, seenRefs);
                ((ArrayNode) schemaNode).set(i, resolvedChildNode);
            }
        }
        // For other types (value nodes), return as is
        return schemaNode;
    }


    private JsonNode resolveRef(String ref, JsonNode rootSchemaNode, String currentSchemaId) throws IOException {
        if (ref.startsWith("#")) {
            // Local reference within the current schema
            return resolveJsonPointer(rootSchemaNode, ref);
        } else {
            // Handle external references
            URI refUri = URI.create(ref);

            String refSchemaId;
            String refFragment;

            if (refUri.isAbsolute()) {
                // Absolute URI
                refSchemaId = refUri.toString().split("#")[0];
                refFragment = refUri.getFragment();
            } else {
                // Relative URI
                if (currentSchemaId == null) {
                    throw new IllegalArgumentException("Cannot resolve relative URI without current schema ID");
                }
                URI currentSchemaUri = URI.create(currentSchemaId);
                URI resolvedUri = currentSchemaUri.resolve(refUri);
                refSchemaId = resolvedUri.toString().split("#")[0];
                refFragment = resolvedUri.getFragment();
            }

            String referencedSchemaContent = schemas.get(refSchemaId);
            if (referencedSchemaContent == null) {
                throw new IllegalArgumentException("Referenced schema not found for ref: " + refSchemaId);
            }

            JsonNode referencedSchemaNode = objectMapper.readTree(referencedSchemaContent);

            if (refFragment != null && !refFragment.isEmpty()) {
                // Resolve JSON Pointer in the referenced schema
                String fragment = "#" + refFragment;
                return resolveJsonPointer(referencedSchemaNode, fragment);
            } else {
                return referencedSchemaNode;
            }
        }
    }


    private JsonNode resolveJsonPointer(JsonNode schemaNode, String pointer) {
        // Remove the leading '#' if present
        if (pointer.startsWith("#")) {
            pointer = pointer.substring(1);
        }
        // Ensure that the pointer starts with '/', as required by JsonPointer
        if (!pointer.startsWith("/")) {
            throw new IllegalArgumentException("Invalid input: JSON Pointer expression must start with '/': \"" + pointer + "\"");
        }
        // Use Jackson's at() method to resolve JSON Pointer
        JsonNode resolvedNode = schemaNode.at(pointer);
        if (resolvedNode.isMissingNode()) {
            throw new IllegalArgumentException("JSON Pointer not found: " + pointer);
        }
        return resolvedNode;
    }

}

