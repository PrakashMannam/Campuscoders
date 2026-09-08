package com.campuscoders.backend.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI campusCodersOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Campus Coders API")
                        .description("REST API documentation for Campus Coders student learning platform")
                        .version("1.0")
                        .contact(new Contact()
                                .name("Prakash Mannam")
                                .email("prakashmannam8@gmail.com")))
                // Adds the "Authorize" button in Swagger UI to test protected endpoints with
                // JWT
                .addSecurityItem(new SecurityRequirement().addList("Bearer Authentication"))
                .components(new Components().addSecuritySchemes("Bearer Authentication",
                        new SecurityScheme()
                                .name("Bearer Authentication")
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}