package com.cobrojuridico.auth.infrastructure.config;

import com.cobrojuridico.auth.application.usecases.ValidateTokenUseCase;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Aspecto para validación de permisos usando anotaciones.
 * 
 * @author Equipo de Desarrollo
 * @version 1.0.0
 */
@Aspect
@Component
public class PermissionAspect {

    private final ValidateTokenUseCase validateTokenUseCase;

    @Autowired
    public PermissionAspect(ValidateTokenUseCase validateTokenUseCase) {
        this.validateTokenUseCase = validateTokenUseCase;
    }

    @Around("@annotation(requirePermission)")
    public Object checkPermission(ProceedingJoinPoint joinPoint, RequirePermission requirePermission) throws Throwable {
        
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
        String token = extractTokenFromRequest(request);
        
        if (token == null) {
            throw new AccessDeniedException("Token de acceso requerido");
        }
        
        boolean hasPermission = validateTokenUseCase.hasPermission(
                token, 
                requirePermission.resource(), 
                requirePermission.action()
        );
        
        if (!hasPermission) {
            throw new AccessDeniedException("Permisos insuficientes para acceder a este recurso");
        }
        
        return joinPoint.proceed();
    }

    private String extractTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}