package com.cobrojuridico.auth.application.usecases;

import com.cobrojuridico.auth.application.dtos.LoginResponse;
import com.cobrojuridico.auth.application.ports.TokenService;
import com.cobrojuridico.auth.domain.entities.Usuario;
import com.cobrojuridico.auth.domain.repositories.PermisoRepository;
import com.cobrojuridico.auth.domain.repositories.RolRepository;
import com.cobrojuridico.auth.domain.repositories.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Caso de uso para renovación de tokens.
 * 
 * @author Equipo de Desarrollo
 * @version 1.0.0
 */
@Service
public class RefreshTokenUseCase {

    private final TokenService tokenService;
    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PermisoRepository permisoRepository;

    @Autowired
    public RefreshTokenUseCase(TokenService tokenService,
                              UsuarioRepository usuarioRepository,
                              RolRepository rolRepository,
                              PermisoRepository permisoRepository) {
        this.tokenService = tokenService;
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.permisoRepository = permisoRepository;
    }

    public LoginResponse execute(String refreshToken) {
        // Validar refresh token
        if (!tokenService.validateToken(refreshToken)) {
            throw new RuntimeException("Token de renovación inválido");
        }

        // Obtener usuario del token
        String userId = tokenService.getUserIdFromToken(refreshToken);
        Usuario usuario = usuarioRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Validar estado del usuario
        if (!usuario.estaActivo() || usuario.estaBloqueado()) {
            throw new RuntimeException("Usuario inactivo o bloqueado");
        }

        // Obtener roles y permisos actualizados
        List<String> roles = rolRepository.findByUsuarioId(usuario.getIdUsuario())
                .stream()
                .map(rol -> rol.getNombreRol())
                .collect(Collectors.toList());

        List<String> permissions = permisoRepository.findByUsuarioId(usuario.getIdUsuario())
                .stream()
                .map(permiso -> permiso.getPermisoCompleto())
                .collect(Collectors.toList());

        // Generar nuevos tokens
        String newAccessToken = tokenService.generateAccessToken(
                usuario.getIdUsuario(),
                usuario.getCorreoElectronico(),
                roles,
                permissions
        );

        String newRefreshToken = tokenService.generateRefreshToken(usuario.getIdUsuario());

        return new LoginResponse(
                newAccessToken,
                newRefreshToken,
                usuario.getIdUsuario(),
                usuario.getCorreoElectronico(),
                usuario.getNombreCompleto(),
                usuario.esPrimerAcceso(),
                roles,
                permissions
        );
    }
}