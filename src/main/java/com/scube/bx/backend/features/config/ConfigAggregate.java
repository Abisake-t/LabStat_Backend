package com.scube.bx.backend.features.config;

import com.scube.bx.backend.db.entity.Carrier;
import com.scube.bx.backend.db.entity.JsonSchema;
import com.scube.bx.backend.db.entity.Prompt;
import com.scube.bx.backend.db.entity.UIField;
import lombok.Builder;

import java.util.List;
import java.util.Map;

@Builder
public record ConfigAggregate(
        List<JsonSchema> jsonSchemas,
        List<UIField> uiFields,
        List<Prompt> prompts,
        List<Carrier> carriers,
        Map<String, String> appProperties
) {
    public record AppProperty(String key, String value){
        public static List<AppProperty> of(Map<String, String> map) {
            return map.entrySet().stream()
                    .map(entry -> new AppProperty(entry.getKey(), entry.getValue()))
                    .toList();
        }
    }
}


