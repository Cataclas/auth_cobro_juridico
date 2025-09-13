package com.cobrojuridico.auth.infrastructure.config;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * Utilidades de seguridad para obtener información del usuario autenticado.
 * 
 * @author Equipo de Desarrollo
 * @version 1.0.0
 */
@Component
public class SecurityUtils {

    /**
     * Obtiene el ID del usuario autenticado.
     * 
     * @return ID del usuario o null si no está autenticado
     */
    public String getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof String) {
            return (String) authentication.getPrincipal();
        }
        return null;
    }

    /**
     * Obtiene el email del usuario autenticado.
     * 
     * @return email del usuario o null si no está autenticado
     */
    public String getCurrentUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getDetails() instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> details = (Map<String, Object>) authentication.getDetails();
            return (String) details.get("email");
        }
        return null;
    }

    /**
     * Obtiene los roles del usuario autenticado.
     * 
     * @return lista de roles o lista vacía si no está autenticado
     */
    @SuppressWarnings("unchecked")
    public List<String> getCurrentUserRoles() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getDetails() instanceof Map) {
            Map<String, Object> details = (Map<String, Object>) authentication.getDetails();
            return (List<String>) details.getOrDefault("roles", List.of());
        }
        return List.of();
    }

    /**
     * Obtiene los permisos del usuario autenticado.
     * 
     * @return lista de permisos o lista vacía si no está autenticado
     */
    @SuppressWarnings("unchecked")
    public List<String> getCurrentUserPermissions() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getDetails() instanceof Map) {
            Map<String, Object> details = (Map<String, Object>) authentication.getDetails();
            return (List<String>) details.getOrDefault("permissions", List.of());
        }
        return List.of();
    }

    /**
     * Verifica si el usuario actual tiene un rol específico.
     * 
     * @param role el rol a verificar
     * @return true si tiene el rol, false en caso contrario
     */
    public boolean hasRole(String role) {
        return getCurrentUserRoles().contains(role);
    }

    /**
     * Verifica si el usuario actual tiene un permiso específico.
     * 
     * @param permission el permiso a verificar
     * @return true si tiene el permiso, false en caso contrario
     */
    public boolean hasPermission(String permission) {
        List<String> permissions = getCurrentUserPermissions();
        return permissions.contains(permission) || permissions.contains("*:*");
    }

    /**
     * Verifica si el usuario actual tiene un permiso específico por recurso y acción.
     * 
     * @param resource el recurso
     * @param action la acción
     * @return true si tiene el permiso, false en caso contrario
     */
    public boolean hasPermission(String resource, String action) {
        return hasPermission(resource + ":" + action);
    }

    /**
     * Verifica si hay un usuario autenticado.
     * 
     * @return true si hay un usuario autenticado, false en caso contrario
     */
    public boolean isAuthenticated() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.isAuthenticated() && 
               !"anonymousUser".equals(authentication.getPrincipal());
    }
}