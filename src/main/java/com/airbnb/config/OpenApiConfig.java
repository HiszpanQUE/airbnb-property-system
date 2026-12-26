package com.airbnb.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(title = "Airbnb Clone API", version = "1.0", description = "Dokumentacja API dla aplikacji Airbnb")
)
public class OpenApiConfig {
}
