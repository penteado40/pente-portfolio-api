package com.felipepenteado.portfolioapi.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String API_KEY_SCHEME = "apiKeyAuth";
    private static final String BEARER_SCHEME = "bearerAuth";

    @Bean
    public OpenAPI portfolioApiOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Pente Portfolio API")
                        .description("Receives contact messages and testimonials from the portfolio site frontend")
                        .version("v1"))
                .components(new Components()
                        .addSecuritySchemes(API_KEY_SCHEME, new SecurityScheme()
                                .type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.HEADER)
                                .name("X-API-Key")
                                .description("Shared secret used by the portfolio frontend for submission endpoints"))
                        .addSecuritySchemes(BEARER_SCHEME, new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Admin JWT obtained from POST /auth/login")));
    }
}
