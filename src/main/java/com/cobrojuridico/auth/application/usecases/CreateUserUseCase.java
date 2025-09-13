package com.cobrojuridico.auth.application.usecases;

import com.cobrojuridico.auth.application.dtos.CreateUserRequest;
import com.cobrojuridico.auth.application.ports.NotificationService;
import com.cobrojuridico.auth.application.ports.PasswordService;
import com.cobrojuridico.auth.domain.entities.Rol;
import com.cobrojuridico.auth.domain.entities.RolUsuario;
import com.cobrojuridico.auth.domain.entities.Usuario;
import com.cobrojuridico.auth.domain.repositories.RolRepository;
import com.cobrojuridico.auth.domain.repositories.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Caso de uso para creación de usuarios.
 * 
 * @author Equipo de Desarrollo
 * @version 1.0.0
 */
@Service
@Transactional
public class CreateUserUseCase {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordService passwordService;
    private final NotificationService notificationService;

    @Autowired
    public CreateUserUseCase(UsuarioRepository usuarioRepository,
                            RolRepository rolRepository,
                            PasswordService passwordService,
                            NotificationService notificationService) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordService = passwordService;
        this.notificationService = notificationService;
    }

    public String execute(CreateUserRequest request, String usuarioCreador) {
        // Validar que el correo no exista
        if (usuarioRepository.existsByCorreoElectronico(request.getCorreoElectronico())) {
            throw new RuntimeException("Ya existe un usuario con este correo electrónico");
        }

        // Generar contraseña temporal
        String temporaryPassword = passwordService.generateTemporaryPassword();
        System.out.println("CreateUser - Contraseña temporal generada: " + temporaryPassword);
        String hashedPassword = passwordService.hashPassword(temporaryPassword);

        // Crear usuario
        Usuario usuario = new Usuario(
                request.getNombres(),
                request.getApellidos(),
                request.getCorreoElectronico(),
                hashedPassword,
                usuarioCreador
        );

        // Guardar usuario
        usuario = usuarioRepository.save(usuario);

        // Asignar roles
        if (request.getRoles() != null && !request.getRoles().isEmpty()) {
            for (String nombreRol : request.getRoles()) {
                Rol rol = rolRepository.findByNombreRol(nombreRol)
                        .orElseThrow(() -> new RuntimeException("Rol no encontrado: " + nombreRol));

                RolUsuario rolUsuario = new RolUsuario(usuario, rol, usuarioCreador);
                usuario.getRoles().add(rolUsuario);
            }
            usuarioRepository.save(usuario);
        }

        // Enviar correo de bienvenida
        boolean emailSent = notificationService.sendWelcomeEmail(
                usuario.getCorreoElectronico(),
                usuario.getNombreCompleto(),
                temporaryPassword
        );

        if (!emailSent) {
            // Log warning pero no fallar el proceso
            System.out.println("Warning: No se pudo enviar el correo de bienvenida a " + usuario.getCorreoElectronico());
        }

        return usuario.getIdUsuario();
    }
}