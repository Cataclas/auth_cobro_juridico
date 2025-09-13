package com.cobrojuridico.auth.application.usecases;

import com.cobrojuridico.auth.application.ports.NotificationService;
import com.cobrojuridico.auth.application.ports.PasswordService;
import com.cobrojuridico.auth.domain.entities.Usuario;
import com.cobrojuridico.auth.domain.repositories.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Caso de uso para cambio de contraseña.
 * 
 * @author Equipo de Desarrollo
 * @version 1.0.0
 */
@Service
@Transactional
public class ChangePasswordUseCase {

    private final UsuarioRepository usuarioRepository;
    private final PasswordService passwordService;
    private final NotificationService notificationService;

    @Autowired
    public ChangePasswordUseCase(UsuarioRepository usuarioRepository,
                                PasswordService passwordService,
                                NotificationService notificationService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordService = passwordService;
        this.notificationService = notificationService;
    }

    public void execute(String userId, String currentPassword, String newPassword) {
        // Buscar usuario
        Usuario usuario = usuarioRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Validar contraseña actual
        if (!passwordService.verifyPassword(currentPassword, usuario.getHashContrasenia())) {
            throw new RuntimeException("La contraseña actual es incorrecta");
        }

        // Validar nueva contraseña
        if (!passwordService.isValidPassword(newPassword)) {
            throw new RuntimeException("La nueva contraseña no cumple con los requisitos de seguridad");
        }

        // Actualizar contraseña
        String hashedNewPassword = passwordService.hashPassword(newPassword);
        usuario.setHashContrasenia(hashedNewPassword);
        
        // Marcar primer acceso como completado si aplica
        if (usuario.esPrimerAcceso()) {
            usuario.marcarPrimerAccesoCompletado();
        }

        usuarioRepository.save(usuario);

        // Enviar notificación
        notificationService.sendPasswordChangedNotification(
                usuario.getCorreoElectronico(),
                usuario.getNombreCompleto()
        );
    }
}