package com.cobrojuridico.auth.infrastructure.external;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Map;

/**
 * Cliente para el servicio externo de envío de correos.
 * 
 * @author Equipo de Desarrollo
 * @version 1.0.0
 */
@Component
public class EmailServiceClient {

    private final WebClient webClient;
    private final Duration timeout;

    public EmailServiceClient(@Value("${external.email-service.url}") String baseUrl,
                             @Value("${external.email-service.timeout:10000}") long timeoutMs) {
        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .build();
        this.timeout = Duration.ofMillis(timeoutMs);
    }

    /**
     * Envía un correo electrónico.
     * 
     * @param destinatario correo del destinatario
     * @param asunto asunto del correo
     * @param mensaje contenido del mensaje
     * @return true si se envió correctamente, false en caso contrario
     */
    public boolean enviarCorreo(String destinatario, String asunto, String mensaje) {
        try {
            Map<String, Object> request = Map.of(
                "destinatario", destinatario,
                "asunto", asunto,
                "mensaje", mensaje
            );

            Boolean resultado = webClient.post()
                    .uri("/api/email/send")
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(Boolean.class)
                    .timeout(timeout)
                    .block();

            return Boolean.TRUE.equals(resultado);
        } catch (Exception e) {
            // Log error pero no fallar el proceso principal
            return false;
        }
    }

    /**
     * Envía un correo usando una plantilla.
     * 
     * @param destinatario correo del destinatario
     * @param plantilla nombre de la plantilla
     * @param variables variables para la plantilla
     * @return true si se envió correctamente, false en caso contrario
     */
    public boolean enviarCorreoConPlantilla(String destinatario, String plantilla, Map<String, Object> variables) {
        try {
            System.out.println("EmailServiceClient - Enviando correo a: " + destinatario + ", plantilla: " + plantilla);
            
            // Construir mensaje con variables
            String mensaje = construirMensaje(plantilla, variables);
            
            Map<String, Object> request = Map.of(
                "to", new String[]{destinatario},
                "subject", getSubject(plantilla),
                "title", getTitle(plantilla),
                "message", mensaje,
                "template", plantilla,
                "requiereCifrado", false
            );
            
            System.out.println("EmailServiceClient - Request: " + request);

            Map resultado = webClient.post()
                    .uri("/servicios")
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .timeout(timeout)
                    .block();

            System.out.println("EmailServiceClient - Respuesta: " + resultado);
            return resultado != null;
        } catch (Exception e) {
            System.out.println("EmailServiceClient - Error: " + e.getMessage());
            return false;
        }
    }
    
    private String construirMensaje(String plantilla, Map<String, Object> variables) {
        if ("WELCOME_USER".equals(plantilla)) {
            return String.format(
                "Bienvenido %s,\n\n" +
                "Tu cuenta ha sido creada exitosamente.\n" +
                "Correo: %s\n" +
                "Contraseña temporal: %s\n\n" +
                "Por favor, cambia tu contraseña en el primer acceso.\n" +
                "URL del sistema: %s",
                variables.get("nombreCompleto"),
                variables.get("correoElectronico"),
                variables.get("contrasenaTemporal"),
                variables.get("urlSistema")
            );
        }
        return "Notificación del sistema";
    }
    
    private String getSubject(String plantilla) {
        if ("WELCOME_USER".equals(plantilla)) {
            return "Bienvenido al Sistema de Cobro Jurídico";
        }
        return "Notificación del Sistema";
    }
    
    private String getTitle(String plantilla) {
        if ("WELCOME_USER".equals(plantilla)) {
            return "Cuenta Creada Exitosamente";
        }
        return "Sistema de Autenticación";
    }
}