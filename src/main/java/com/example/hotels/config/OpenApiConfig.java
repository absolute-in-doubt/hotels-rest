package com.example.hotels.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.parameters.Parameter;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.customizers.ParameterCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Fitness Tracker API")
                        .version("1.0.0")
                        .description("Hotels api docs")
                        .contact(new Contact()
                                .name("Hotels")
                                .url("https://example.com")));
    }

    @Bean
    public ParameterCustomizer parameterCustomizer() {
        return (parameter, methodParameter) -> {
            if (methodParameter.getParameterType().equals(List.class)) {
                parameter.setExplode(true);
                parameter.setStyle(Parameter.StyleEnum.FORM);
            }
            return parameter;
        };
    }

    private Schema<?> createErrorResponseSchema() {
        return new ObjectSchema()
                .addProperty("error", new ObjectSchema()
                        .addProperty("message", new Schema<>().type("string").example("Resource not found"))
                        .addProperty("status", new Schema<>().type("integer").example(404))
                        .addProperty("timestamp", new Schema<>().type("string").format("date-time")));
    }
}
