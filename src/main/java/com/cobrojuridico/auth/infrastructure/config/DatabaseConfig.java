package com.cobrojuridico.auth.infrastructure.config;

import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Configuración de la base de datos y JPA.
 * 
 * @author Equipo de Desarrollo
 * @version 1.0.0
 */
@Configuration
@EnableJpaRepositories(basePackages = "com.cobrojuridico.auth.infrastructure.persistence")
@EntityScan(basePackages = "com.cobrojuridico.auth.domain.entities")
@EnableTransactionManagement
public class DatabaseConfig {
    // Configuración automática por Spring Boot
}