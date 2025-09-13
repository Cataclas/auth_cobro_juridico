package com.cobrojuridico.auth.infrastructure.config;

import com.cobrojuridico.auth.application.ports.NotificationService;
import com.cobrojuridico.auth.infrastructure.external.EmailServiceClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Implementación del servicio de notificaciones por correo.
 * 
 * @author Equipo de Desarrollo
 * @version 1.0.0
 */
@Service
public class EmailNotificationService implements NotificationService {

    private final EmailServiceClient emailServiceClient;

    @Autowired
    public EmailNotificationService(EmailServiceClient emailServiceClient) {
        this.emailServiceClient = emailServiceClient;
    }

    @Override
    public boolean sendWelcomeEmail(String email, String fullName, String temporaryPassword) {
        System.out.println("EmailNotificationService - Enviando correo de bienvenida a: " + email);
        Map<String, Object> variables = Map.of(
                "nombreCompleto", fullName,
                "correoElectronico", email,
                "contrasenaTemporal", temporaryPassword,
                "urlSistema", "https://cobrojuridico.com/login"
        );

        boolean result = emailServiceClient.enviarCorreoConPlantilla(
                email,
                "WELCOME_USER",
                variables
        );
        
        System.out.println("EmailNotificationService - Resultado envío: " + result);
        return result;
    }

    @Override
    public boolean sendPasswordResetEmail(String email, String fullName, String otpCode) {
        try {
            Map<String, Object> variables = Map.of(
                    "nombreCompleto", fullName,
                    "codigoOTP", otpCode,
                    "urlReset", "https://cobrojuridico.com/reset-password"
            );

            return emailServiceClient.enviarCorreoConPlantilla(
                    email,
                    "PASSWORD_RESET",
                    variables
            );
        } catch (Exception e) {
            System.out.println("EmailNotificationService - Error al enviar email: " + e.getMessage());
            // Retornar true para no fallar el proceso principal ya que el OTP se envió por el servicio OTP
            return true;
        }
    }

    @Override
    public boolean sendPasswordChangedNotification(String email, String fullName) {
        Map<String, Object> variables = Map.of(
                "nombreCompleto", fullName,
                "fechaCambio", java.time.LocalDateTime.now().toString()
        );

        return emailServiceClient.enviarCorreoConPlantilla(
                email,
                "PASSWORD_CHANGED",
                variables
        );
    }
}