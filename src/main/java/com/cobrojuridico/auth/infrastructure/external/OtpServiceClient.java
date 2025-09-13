package com.cobrojuridico.auth.infrastructure.external;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.Map;

/**
 * Cliente para el servicio externo de OTP.
 * 
 * @author Equipo de Desarrollo
 * @version 1.0.0
 */
@Component
public class OtpServiceClient {

    private final WebClient webClient;
    private final Duration timeout;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public OtpServiceClient(@Value("${external.otp-service.url}") String baseUrl,
                           @Value("${external.otp-service.timeout:5000}") long timeoutMs) {
        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .build();
        this.timeout = Duration.ofMillis(timeoutMs);
    }

    /**
     * Genera un código OTP para un usuario.
     * 
     * @param correoElectronico correo del usuario
     * @param tipoOtp tipo de OTP (PASSWORD_RESET, etc.)
     * @return el código OTP generado o null si hay error
     */
    public String generarOtp(String correoElectronico, String tipoOtp) {
        try {
            System.out.println("OtpServiceClient - Llamando a servicio OTP: " + correoElectronico);
            Map<String, Object> request = Map.of(
                "identificador", correoElectronico,
                "email", correoElectronico,
                "celular", "",
                "tipoEnvio", "EMAIL"
            );

            String result = webClient.post()
                    .uri("/servicios/generacion")
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(timeout)
                    .block();
            
            System.out.println("OtpServiceClient - Respuesta OTP: " + result);
            
            // Parsear respuesta JSON
            JsonNode jsonNode = objectMapper.readTree(result);
            if (jsonNode.get("exitoso").asBoolean()) {
                return jsonNode.get("token").asText();
            }
            return null;
        } catch (Exception e) {
            System.out.println("OtpServiceClient - Error: " + e.getMessage());
            return null;
        }
    }

    /**
     * Valida un código OTP.
     * 
     * @param correoElectronico correo del usuario
     * @param codigo código OTP a validar
     * @param tipoOtp tipo de OTP
     * @return true si el código es válido, false en caso contrario
     */
    public boolean validarOtp(String token, String codigo) {
        try {
            System.out.println("OtpServiceClient - Validando con token: " + token + ", codigo: " + codigo);
            Map<String, Object> request = Map.of(
                "token", token,
                "codigo", codigo
            );

            String result = webClient.post()
                    .uri("/servicios/validacion")
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(timeout)
                    .block();

            System.out.println("OtpServiceClient - Respuesta validación: " + result);
            
            // Parsear respuesta JSON
            JsonNode jsonNode = objectMapper.readTree(result);
            boolean isValid = jsonNode.get("exitoso").asBoolean();
            System.out.println("OtpServiceClient - Resultado validación: " + isValid);
            return isValid;
        } catch (Exception e) {
            System.out.println("OtpServiceClient - Error validando: " + e.getMessage());
            return false;
        }
    }
    
    // Método legacy para compatibilidad
    public boolean validarOtp(String correoElectronico, String codigo, String tipoOtp) {
        // Este método ya no se puede usar sin el token
        return false;
    }
}