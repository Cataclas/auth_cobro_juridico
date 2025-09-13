package com.cobrojuridico.auth.application.ports;

/**
 * Puerto para servicios de manejo de contraseñas.
 * 
 * @author Equipo de Desarrollo
 * @version 1.0.0
 */
public interface PasswordService {

    String hashPassword(String password);
    
    boolean verifyPassword(String password, String hashedPassword);
    
    String generateTemporaryPassword();
    
    boolean isValidPassword(String password);
}