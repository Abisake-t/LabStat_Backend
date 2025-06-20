package com.scube.bx.backend.features.config;

import com.scube.bx.backend.features.comparator.carrier.CarrierService;
import com.scube.bx.backend.features.inference.prompt.PromptService;
import com.scube.bx.backend.features.schema.JsonSchemaService;
import com.scube.bx.backend.features.ui.UIService;
import com.scube.config_utils.app_property.utils.AppPropertyUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class ConfigService {
    private final JsonSchemaService jsonSchemaService;
    private final UIService uiService;
    private final PromptService promptService;
    private final CarrierService carrierService;

    public ConfigAggregate getConfig() {
        return new ConfigAggregate(
                jsonSchemaService.findAll(),
                uiService.findAll(),
                promptService.findAll(),
                carrierService.findAll(),
                AppPropertyUtils.getAll()
        );
    }

    @Transactional
    public ConfigAggregate importConfig(PutConfigAggregateDTO config) {
        var configAggregateBuilder = ConfigAggregate.builder();
        if (config.jsonSchemas() != null) {
            configAggregateBuilder.jsonSchemas(jsonSchemaService.put(config.jsonSchemas()));
        }

        if (config.carriers() != null) {
            configAggregateBuilder.carriers(carrierService.put(config.carriers()));
        }

        if (config.uiFields() != null) {
            configAggregateBuilder.uiFields(uiService.put(config.uiFields()));
        }

        if (config.prompts() != null) {
            configAggregateBuilder.prompts(promptService.put(config.prompts()));
        }

        if (config.appProperties() != null) {
            AppPropertyUtils.putAll((Map<String, Object>) (Map<?,?>) config.appProperties());
            AppPropertyUtils.evict();
            configAggregateBuilder.appProperties(AppPropertyUtils.getAll());
        }

        return configAggregateBuilder.build();
    }
}
