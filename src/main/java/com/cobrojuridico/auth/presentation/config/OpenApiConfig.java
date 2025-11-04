package com.cobrojuridico.auth.presentation.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuración de OpenAPI/Swagger para documentación de la API.
 * 
 * @author Equipo de Desarrollo
 * @version 1.0.0
 */
@Configuration
public class OpenApiConfig {

    @Value("${server.port}")
    private String serverPort;
    
    @Value("${server.servlet.context-path}")
    private String contextPath;

    @Bean
    public OpenAPI customOpenAPI() {
        String serverUrl = "http://localhost:" + serverPort + contextPath;
        
        return new OpenAPI()
                .servers(List.of(
                        new Server().url(serverUrl).description("Local Server")
                ))
                .info(new Info()
                        .title("Auth Service API")
                        .description("Sistema de Autenticación y Autorización - Cobro Jurídico")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("DTD")
                                .email("catalina.clavijo@bancoldex.com"))
                        .license(new License()
                                .name("Propietario")
                                .url("https://bancoldex.com")))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("Token JWT para autenticación")));
    }
}