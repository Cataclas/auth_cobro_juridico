package com.cobrojuridico.auth.application.usecases;

import com.cobrojuridico.auth.application.dtos.LoginRequest;
import com.cobrojuridico.auth.application.dtos.LoginResponse;
import com.cobrojuridico.auth.application.ports.PasswordService;
import com.cobrojuridico.auth.application.ports.TokenService;
import com.cobrojuridico.auth.domain.entities.Usuario;
import com.cobrojuridico.auth.domain.repositories.ParametroRepository;
import com.cobrojuridico.auth.domain.repositories.PermisoRepository;
import com.cobrojuridico.auth.domain.repositories.RolRepository;
import com.cobrojuridico.auth.domain.repositories.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Caso de uso para autenticación de usuarios.
 * 
 * @author Equipo de Desarrollo
 * @version 1.0.0
 */
@Service
@Transactional
public class LoginUseCase {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PermisoRepository permisoRepository;
    private final ParametroRepository parametroRepository;
    private final PasswordService passwordService;
    private final TokenService tokenService;

    @Autowired
    public LoginUseCase(UsuarioRepository usuarioRepository,
                       RolRepository rolRepository,
                       PermisoRepository permisoRepository,
                       ParametroRepository parametroRepository,
                       PasswordService passwordService,
                       TokenService tokenService) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.permisoRepository = permisoRepository;
        this.parametroRepository = parametroRepository;
        this.passwordService = passwordService;
        this.tokenService = tokenService;
    }

    public LoginResponse execute(LoginRequest request) {
        // Buscar usuario
        Usuario usuario = usuarioRepository.findByCorreoElectronico(request.getCorreoElectronico())
                .orElseThrow(() -> new RuntimeException("Credenciales inválidas"));

        // Validar estado del usuario
        if (usuario.estaBloqueado()) {
            throw new RuntimeException("Usuario bloqueado: " + usuario.getMotivoBloqueo());
        }

        if (!usuario.estaActivo()) {
            throw new RuntimeException("Usuario inactivo");
        }

        // Validar contraseña
        if (!passwordService.verifyPassword(request.getContrasenia(), usuario.getHashContrasenia())) {
            handleFailedLogin(usuario);
            throw new RuntimeException("Credenciales inválidas");
        }

        // Login exitoso
        handleSuccessfulLogin(usuario);

        // Obtener roles y permisos
        List<String> roles = rolRepository.findByUsuarioId(usuario.getIdUsuario())
                .stream()
                .map(rol -> rol.getNombreRol())
                .collect(Collectors.toList());
        
        System.out.println("🔍 DEBUG LOGIN - Usuario ID: " + usuario.getIdUsuario());
        System.out.println("🔍 DEBUG LOGIN - Roles encontrados: " + roles);

        // Obtener permisos a través de los roles del usuario
        List<String> permissions = roles.stream()
                .flatMap(roleName -> {
                    return rolRepository.findByNombreRol(roleName)
                            .map(rol -> permisoRepository.findByRolId(rol.getIdRol()))
                            .orElse(List.of())
                            .stream()
                            .map(permiso -> permiso.getNombrePermiso());
                })
                .distinct()
                .collect(Collectors.toList());
        
        System.out.println("🔍 DEBUG LOGIN - Permisos encontrados: " + permissions);

        // Generar tokens
        String accessToken = tokenService.generateAccessToken(
                usuario.getIdUsuario(),
                usuario.getCorreoElectronico(),
                roles,
                permissions
        );

        String refreshToken = tokenService.generateRefreshToken(usuario.getIdUsuario());

        return new LoginResponse(
                accessToken,
                refreshToken,
                usuario.getIdUsuario(),
                usuario.getCorreoElectronico(),
                usuario.getNombreCompleto(),
                usuario.esPrimerAcceso(),
                roles,
                permissions
        );
    }

    private void handleFailedLogin(Usuario usuario) {
        usuario.incrementarIntentosFallidos();
        
        int maxIntentos = parametroRepository.findValueByKey("AUTH", "MAX_LOGIN_ATTEMPTS")
                .map(Integer::parseInt)
                .orElse(3);

        if (usuario.getIntentosFallidos() >= maxIntentos) {
            usuario.bloquear("Máximo número de intentos fallidos excedido");
        }

        usuarioRepository.save(usuario);
    }

    private void handleSuccessfulLogin(Usuario usuario) {
        usuario.reiniciarIntentosFallidos();
        usuario.actualizarUltimoLogin();
        usuarioRepository.save(usuario);
    }
}