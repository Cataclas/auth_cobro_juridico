package com.cobrojuridico.auth.presentation.controllers;

import com.cobrojuridico.auth.domain.repositories.UsuarioRepository;
import com.cobrojuridico.auth.presentation.dtos.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Controlador para verificación de salud del servicio.
 * 
 * @author Equipo de Desarrollo
 * @version 1.0.0
 */
@RestController
@RequestMapping("/health")
@Tag(name = "Salud del Sistema", description = "Endpoints para verificación de salud")
public class HealthController {

    private final UsuarioRepository usuarioRepository;

    @Autowired
    public HealthController(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping
    @Operation(summary = "Verificar salud", description = "Verifica el estado de salud del servicio")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Servicio saludable"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "503", description = "Servicio no disponible")
    })
    public ResponseEntity<ApiResponse<Map<String, Object>>> health() {
        try {
            // Verificar conectividad a base de datos
            long userCount = usuarioRepository.countActiveUsers();
            
            Map<String, Object> healthInfo = Map.of(
                "status", "UP",
                "timestamp", LocalDateTime.now(),
                "service", "auth-service",
                "version", "1.0.0",
                "database", "CONNECTED",
                "activeUsers", userCount
            );
            
            return ResponseEntity.ok(ApiResponse.success("Servicio saludable", healthInfo));
        } catch (Exception e) {
            Map<String, Object> healthInfo = Map.of(
                "status", "DOWN",
                "timestamp", LocalDateTime.now(),
                "service", "auth-service",
                "version", "1.0.0",
                "database", "DISCONNECTED",
                "error", e.getMessage()
            );
            
            return ResponseEntity.status(503)
                    .body(ApiResponse.error("Servicio no disponible"));
        }
    }
}