package soa.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Booking Service API",
                version = "1.0",
                description = "API documentation for Garage Management - Booking Service"
        )
)
public class OpenApiConfig {
}
