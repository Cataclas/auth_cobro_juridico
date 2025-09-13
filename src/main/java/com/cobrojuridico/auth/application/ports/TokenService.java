package com.cobrojuridico.auth.application.ports;

import java.util.List;

/**
 * Puerto para servicios de tokens JWT.
 * 
 * @author Equipo de Desarrollo
 * @version 1.0.0
 */
public interface TokenService {

    String generateAccessToken(String userId, String email, List<String> roles, List<String> permissions);
    
    String generateRefreshToken(String userId);
    
    boolean validateToken(String token);
    
    String getUserIdFromToken(String token);
    
    String getEmailFromToken(String token);
    
    List<String> getRolesFromToken(String token);
    
    List<String> getPermissionsFromToken(String token);
    
    boolean isTokenExpired(String token);
}