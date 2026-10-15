package com.abc.order_management.security;   // use the same package line as your SecurityConfig

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI orderManagementOpenApi() {
        String schemeName = "bearerAuth";

        // 1. Describe how security works: a JWT sent as a Bearer token
        SecurityScheme scheme = new SecurityScheme();
        scheme.setName(schemeName);
        scheme.setType(SecurityScheme.Type.HTTP);
        scheme.setScheme("bearer");
        scheme.setBearerFormat("JWT");

        Components components = new Components();
        components.addSecuritySchemes(schemeName, scheme);

        // 2. Say that the APIs use this scheme
        SecurityRequirement requirement = new SecurityRequirement();
        requirement.addList(schemeName);

        // 3. Title shown at the top of the page
        Info info = new Info();
        info.setTitle("Distributor Order Management API");
        info.setVersion("1.0");
        info.setDescription("Admin and Distributor APIs with JWT security");

        OpenAPI openApi = new OpenAPI();
        openApi.setInfo(info);
        openApi.setComponents(components);
        openApi.addSecurityItem(requirement);
        return openApi;
    }
}