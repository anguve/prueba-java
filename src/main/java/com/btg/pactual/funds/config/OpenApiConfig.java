package com.btg.pactual.funds.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;

@Configuration
public class OpenApiConfig {

    public static final String SECURITY_SCHEME_NAME = "bearer-jwt";

    @Bean
    public OpenAPI fundsOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("API gestión de fondos")
                        .version("1.0.0")
                        .description(
                                "Prueba técnica Back End: suscripción/cancelación de fondos, historial, notificaciones (canal EMAIL o SMS) y autenticación JWT.")
                        .contact(new Contact().name("Equipo desarrollo")))
                .components(new Components()
                        .addSecuritySchemes(
                                SECURITY_SCHEME_NAME,
                                new SecurityScheme()
                                        .name(SECURITY_SCHEME_NAME)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("Token obtenido en POST /api/v1/auth/login o /api/v1/auth/register")));
    }
}
