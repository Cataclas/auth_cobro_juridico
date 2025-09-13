package com.cobrojuridico.auth.infrastructure.config;

import com.cobrojuridico.auth.application.ports.TokenService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Filtro JWT para autenticación automática.
 * 
 * @author Equipo de Desarrollo
 * @version 1.0.0
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final TokenService tokenService;

    @Autowired
    public JwtAuthenticationFilter(TokenService tokenService) {
        this.tokenService = tokenService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                   HttpServletResponse response, 
                                   FilterChain filterChain) throws ServletException, IOException {
        
        String token = extractTokenFromRequest(request);
        System.out.println("JWT Filter - Token: " + (token != null ? "Present" : "Null"));
        
        if (token != null) {
            boolean isValid = tokenService.validateToken(token);
            System.out.println("JWT Filter - Token valid: " + isValid);
            
            if (isValid) {
                String userId = tokenService.getUserIdFromToken(token);
                String email = tokenService.getEmailFromToken(token);
                List<String> roles = tokenService.getRolesFromToken(token);
                List<String> permissions = tokenService.getPermissionsFromToken(token);
                
                System.out.println("JWT Filter - UserId: " + userId + ", Roles: " + roles);
                
                // Crear authorities combinando roles y permisos
                List<SimpleGrantedAuthority> authorities = roles.stream()
                        .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                        .collect(Collectors.toList());
                
                permissions.stream()
                        .map(SimpleGrantedAuthority::new)
                        .forEach(authorities::add);
                
                // Crear authentication
                UsernamePasswordAuthenticationToken authentication = 
                        new UsernamePasswordAuthenticationToken(userId, null, authorities);
                
                // Agregar detalles adicionales
                authentication.setDetails(Map.of(
                        "userId", userId,
                        "email", email,
                        "roles", roles,
                        "permissions", permissions
                ));
                
                SecurityContextHolder.getContext().setAuthentication(authentication);
                System.out.println("JWT Filter - Authentication set successfully");
            }
        }
        
        filterChain.doFilter(request, response);
    }

    private String extractTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}