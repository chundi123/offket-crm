package com.offket.crm.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import java.util.Arrays;

@Configuration
public class SwaggerConfig {

    private final Environment environment;
    
    @Value("${springdoc.swagger-ui.enabled:true}")
    private boolean swaggerEnabled;

    public SwaggerConfig(Environment environment) {
        this.environment = environment;
    }
    
    private boolean isProduction() {
        return Arrays.asList(environment.getActiveProfiles()).contains("prod");
    }

    @Bean
    public OpenAPI customOpenAPI() {
        // PRODUCTION: Return minimal config if Swagger is disabled
        if (isProduction() && !swaggerEnabled) {
            return new OpenAPI()
                    .info(new Info()
                            .title("CRM System API")
                            .version("1.0.0")
                            .description("API documentation disabled in production"));
        }
        
        return new OpenAPI()
                .info(new Info()
                        .title("CRM System API")
                        .version("1.0.0")
                        .description("Comprehensive API for managing CRM operations including users, leads, deals, contacts, tickets, and tasks")
                        .contact(new Contact()
                                .name("CRM Support")
                                .email("support@offket.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0.html")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("JWT token authentication")));
    }
}