package com.easyjet.turnperformance.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI / Swagger metadata for the turn performance API.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI turnPerformanceOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Aircraft Turn Performance API")
                        .description("SLA and turn performance endpoints for the aircraft turn dashboard.")
                        .version("1.0.0"));
    }
}
