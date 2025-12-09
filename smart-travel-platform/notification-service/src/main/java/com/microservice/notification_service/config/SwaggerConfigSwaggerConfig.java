package com.microservice.notification_service.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Smart Travel Booking Platform",
                version = "1.0",
                description = "Swagger Documentation for Smart Travel Booking Platform"
        )
)
public class SwaggerConfigSwaggerConfig {
}
