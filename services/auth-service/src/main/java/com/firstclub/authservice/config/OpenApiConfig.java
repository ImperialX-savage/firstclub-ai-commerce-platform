package com.firstclub.authservice.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI authServiceOpenApi() {
        String bearerScheme = "bearerAuth";
        return new OpenAPI()
            .info(new Info()
                .title("FirstClub Auth Service API")
                .version("0.1.0")
                .description("Signup, login, JWT, refresh token, and authenticated user APIs."))
            .components(new Components().addSecuritySchemes(
                bearerScheme,
                new SecurityScheme()
                    .name(bearerScheme)
                    .type(SecurityScheme.Type.HTTP)
                    .scheme("bearer")
                    .bearerFormat("JWT")
            ));
    }
}
