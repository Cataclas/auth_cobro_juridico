package com.cobrojuridico.auth.application.usecases;

import com.cobrojuridico.auth.application.ports.NotificationService;
import com.cobrojuridico.auth.domain.entities.Usuario;
import com.cobrojuridico.auth.domain.entities.OtpSession;
import com.cobrojuridico.auth.domain.repositories.UsuarioRepository;
import com.cobrojuridico.auth.infrastructure.external.OtpServiceClient;
import com.cobrojuridico.auth.infrastructure.persistence.OtpSessionJpaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Caso de uso para recuperación de contraseña.
 * 
 * @author Equipo de Desarrollo
 * @version 1.0.0
 */
@Service
@Transactional
public class ForgotPasswordUseCase {

    private final UsuarioRepository usuarioRepository;
    private final OtpServiceClient otpServiceClient;
    private final NotificationService notificationService;
    private final OtpSessionJpaRepository otpSessionRepository;

    @Autowired
    public ForgotPasswordUseCase(UsuarioRepository usuarioRepository,
                                OtpServiceClient otpServiceClient,
                                NotificationService notificationService,
                                OtpSessionJpaRepository otpSessionRepository) {
        this.usuarioRepository = usuarioRepository;
        this.otpServiceClient = otpServiceClient;
        this.notificationService = notificationService;
        this.otpSessionRepository = otpSessionRepository;
    }

    public void execute(String correoElectronico) {
        System.out.println("ForgotPassword - Buscando usuario: " + correoElectronico);
        
        // Buscar usuario
        Usuario usuario = usuarioRepository.findByCorreoElectronico(correoElectronico)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        System.out.println("ForgotPassword - Usuario encontrado: " + usuario.getNombreCompleto());
        
        if (!usuario.estaActivo()) {
            throw new RuntimeException("Usuario inactivo");
        }

        // Generar código OTP
        System.out.println("ForgotPassword - Generando OTP...");
        String otpCode = otpServiceClient.generarOtp(correoElectronico, "PASSWORD_RESET");
        if (otpCode == null) {
            System.out.println("ForgotPassword - Error al generar OTP");
            throw new RuntimeException("Error al generar código de recuperación");
        }
        
        System.out.println("ForgotPassword - OTP generado: " + otpCode);
        
        // Guardar token para validación
        OtpSession session = new OtpSession(correoElectronico, otpCode);
        otpSessionRepository.save(session);

        System.out.println("ForgotPassword - Proceso completado exitosamente (correo enviado por servicio OTP)");
    }
}