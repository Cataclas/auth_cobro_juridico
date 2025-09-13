package com.cobrojuridico.auth.application.usecases;

import com.cobrojuridico.auth.application.ports.NotificationService;
import com.cobrojuridico.auth.application.ports.PasswordService;
import com.cobrojuridico.auth.domain.entities.Usuario;
import com.cobrojuridico.auth.domain.entities.OtpSession;
import com.cobrojuridico.auth.domain.repositories.UsuarioRepository;
import com.cobrojuridico.auth.infrastructure.external.OtpServiceClient;
import com.cobrojuridico.auth.infrastructure.persistence.OtpSessionJpaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Caso de uso para restablecer contraseña con código OTP.
 * 
 * @author Equipo de Desarrollo
 * @version 1.0.0
 */
@Service
@Transactional
public class ResetPasswordUseCase {

    private final UsuarioRepository usuarioRepository;
    private final OtpServiceClient otpServiceClient;
    private final PasswordService passwordService;
    private final NotificationService notificationService;
    private final OtpSessionJpaRepository otpSessionRepository;

    @Autowired
    public ResetPasswordUseCase(UsuarioRepository usuarioRepository,
                               OtpServiceClient otpServiceClient,
                               PasswordService passwordService,
                               NotificationService notificationService,
                               OtpSessionJpaRepository otpSessionRepository) {
        this.usuarioRepository = usuarioRepository;
        this.otpServiceClient = otpServiceClient;
        this.passwordService = passwordService;
        this.notificationService = notificationService;
        this.otpSessionRepository = otpSessionRepository;
    }

    public void execute(String correoElectronico, String otpCode, String newPassword) {
        System.out.println("ResetPassword - Buscando sesión para: " + correoElectronico);
        
        // Buscar sesión OTP
        OtpSession session = otpSessionRepository.findByCorreoElectronico(correoElectronico)
                .orElseThrow(() -> new RuntimeException("No se encontró solicitud de recuperación"));
        
        System.out.println("ResetPassword - Token encontrado: " + session.getToken());
        System.out.println("ResetPassword - Código recibido: " + otpCode);
        
        // Validar código OTP con token guardado
        boolean isValidOtp = otpServiceClient.validarOtp(session.getToken(), otpCode);
        System.out.println("ResetPassword - Validación OTP: " + isValidOtp);
        
        if (!isValidOtp) {
            throw new RuntimeException("Código de verificación inválido o expirado");
        }
        
        // Eliminar sesión usada
        otpSessionRepository.delete(session);
        System.out.println("ResetPassword - Sesión eliminada");

        // Buscar usuario
        Usuario usuario = usuarioRepository.findByCorreoElectronico(correoElectronico)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Validar nueva contraseña
        if (!passwordService.isValidPassword(newPassword)) {
            throw new RuntimeException("La nueva contraseña no cumple con los requisitos de seguridad");
        }

        // Actualizar contraseña
        String hashedPassword = passwordService.hashPassword(newPassword);
        usuario.setHashContrasenia(hashedPassword);
        
        // Desbloquear usuario si estaba bloqueado por intentos fallidos
        if (usuario.estaBloqueado()) {
            usuario.desbloquear();
        }

        usuarioRepository.save(usuario);

        // Enviar notificación
        notificationService.sendPasswordChangedNotification(
                usuario.getCorreoElectronico(),
                usuario.getNombreCompleto()
        );
    }
}