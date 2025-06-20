package com.scube.bx.backend.features.schema;

import com.scube.bx.backend.db.entity.JsonSchema;
import com.scube.bx.backend.db.repository.JsonSchemaRepository;
import com.scube.multi.tenant.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class JsonSchemaFactoryBeanResolver {
    private static ConcurrentHashMap<String, JsonSchemaFactoryBean> cache = new ConcurrentHashMap<>();
    private final JsonSchemaRepository schemaRepository;

    public static void evict(String tenantId) {
        cache.remove(tenantId);
    }

    public void evict() {
        evict(getActiveTenant());
    }

    public JsonSchemaFactoryBean getBean(String tenantId) {
        if (!cache.containsKey(tenantId)) {
            load(tenantId);
        }
        return cache.get(tenantId);
    }

    public JsonSchemaFactoryBean getBean() {
        return getBean(getActiveTenant());
    }

    private void load(String tenant) {
        Map<String, String> schemas = fetchAllSchemas();

        JsonSchemaFactoryBean factory = new JsonSchemaFactoryBean(schemas);

        cache.put(tenant, factory);
    }

    private Map<String, String> fetchAllSchemas() {
        return schemaRepository.findAll().stream()
                .collect(Collectors.toMap(
                        schema -> "urn:jsonschema:" + schema.getName(),
                        JsonSchema::getSchema,
                        (existing, replacement) -> existing
                ));
    }

    private String getActiveTenant() {
        return Objects.requireNonNull(TenantContext.getTenantId());
    }
}
