package com.cobrojuridico.auth.application.ports;

/**
 * Puerto para servicios de notificaciones.
 * 
 * @author Equipo de Desarrollo
 * @version 1.0.0
 */
public interface NotificationService {

    boolean sendWelcomeEmail(String email, String fullName, String temporaryPassword);
    
    boolean sendPasswordResetEmail(String email, String fullName, String otpCode);
    
    boolean sendPasswordChangedNotification(String email, String fullName);
}