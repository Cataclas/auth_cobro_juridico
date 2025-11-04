package com.cobrojuridico.auth.application.usecases;

import com.cobrojuridico.auth.application.ports.TokenService;
import com.cobrojuridico.auth.domain.entities.Usuario;
import com.cobrojuridico.auth.domain.repositories.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Caso de uso para validación de tokens.
 * 
 * @author Equipo de Desarrollo
 * @version 1.0.0
 */
@Service
public class ValidateTokenUseCase {

    private final TokenService tokenService;
    private final UsuarioRepository usuarioRepository;

    @Autowired
    public ValidateTokenUseCase(TokenService tokenService, UsuarioRepository usuarioRepository) {
        this.tokenService = tokenService;
        this.usuarioRepository = usuarioRepository;
    }

    public boolean execute(String token) {
        if (!tokenService.validateToken(token)) {
            return false;
        }

        // Validar que el usuario siga activo
        String userId = tokenService.getUserIdFromToken(token);
        Usuario usuario = usuarioRepository.findById(userId).orElse(null);
        
        return usuario != null && usuario.estaActivo() && !usuario.estaBloqueado();
    }

    public boolean hasPermission(String token, String resource, String action) {
        if (!execute(token)) {
            return false;
        }

        List<String> permissions = tokenService.getPermissionsFromToken(token);
        String requiredPermission = resource.toLowerCase() + ":" + action.toLowerCase();
        
        return permissions.contains(requiredPermission) || permissions.contains("*:*");
    }
}