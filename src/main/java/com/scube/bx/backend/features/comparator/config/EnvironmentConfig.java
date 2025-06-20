package com.scube.bx.backend.features.comparator.config;

import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EnvironmentConfig {
    private final String currentEnvironment;

    public EnvironmentConfig(ApplicationContext context) {
        this.currentEnvironment = context.getEnvironment().getActiveProfiles()[0];
    }

    @Bean
    public String currentEnvironment() {
        return currentEnvironment;
    }
}