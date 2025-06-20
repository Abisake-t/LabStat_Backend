package com.scube.bx.backend;

import com.scube.audit.EnableAuditingLibrary;
import com.scube.rabbit.core.annotation.EnableRabbitMQLibrary;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.web.config.EnableSpringDataWebSupport;

@EnableRabbitMQLibrary(additionalPackages = "com.scube")
@SpringBootApplication
@EnableJpaRepositories(basePackages = {"com.scube"})
@EntityScan(basePackages = {"com.scube"})
@OpenAPIDefinition(info = @Info(title = "S&F Service API", version = "1.0", description = "Swagger Documentation"))
@EnableAuditingLibrary
@EnableSpringDataWebSupport(pageSerializationMode = EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO)
public class BrokerXpressBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(BrokerXpressBackendApplication.class, args);
    }
}
