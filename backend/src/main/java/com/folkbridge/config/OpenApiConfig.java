package com.folkbridge.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

/**
 * OpenAPI / springdoc customisation.
 * Adds a JWT bearer security scheme so Swagger UI can send Authorization: Bearer <token>.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI folkbridgeOpenAPI() {
        SecurityScheme bearerAuth = new SecurityScheme();
        bearerAuth.setType(SecurityScheme.Type.HTTP);
        bearerAuth.setScheme("bearer");
        bearerAuth.setBearerFormat("JWT");
        bearerAuth.setDescription("JWT token obtained from /api/auth/login. Example: Bearer <token>");

        Components components = new Components();
        components.setSecuritySchemes(Map.of("bearerAuth", bearerAuth));

        return new OpenAPI()
                .info(new Info()
                        .title("FolkBridge API")
                        .version("1.0")
                        .description("Location- and category-based performer recommendation for Tamil Nadu folk performers."))
                .components(components);
    }
}
