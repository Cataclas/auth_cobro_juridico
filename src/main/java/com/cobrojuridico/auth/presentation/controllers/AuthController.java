package com.cobrojuridico.auth.presentation.controllers;

import com.cobrojuridico.auth.application.dtos.LoginRequest;
import com.cobrojuridico.auth.application.dtos.LoginResponse;
import com.cobrojuridico.auth.application.usecases.*;
import com.cobrojuridico.auth.infrastructure.config.SecurityUtils;
import com.cobrojuridico.auth.presentation.dtos.ApiResponse;
import com.cobrojuridico.auth.presentation.dtos.ChangePasswordRequest;
import com.cobrojuridico.auth.presentation.dtos.ResetPasswordRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.CrossOrigin;

import java.util.Map;

/**
 * Controlador REST para autenticación y autorización.
 * 
 * @author Equipo de Desarrollo
 * @version 1.0.0
 */
@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:3000"}, allowCredentials = "true")
@Tag(name = "Autenticación", description = "Endpoints para autenticación y autorización")
public class AuthController {

    private final LoginUseCase loginUseCase;
    private final ChangePasswordUseCase changePasswordUseCase;
    private final ForgotPasswordUseCase forgotPasswordUseCase;
    private final ResetPasswordUseCase resetPasswordUseCase;
    private final ValidateTokenUseCase validateTokenUseCase;
    private final RefreshTokenUseCase refreshTokenUseCase;
    private final SecurityUtils securityUtils;
    
    @Value("${cookie.domain:localhost}")
    private String cookieDomain;
    
    @Value("${cookie.secure:false}")
    private boolean cookieSecure;

    @Autowired
    public AuthController(LoginUseCase loginUseCase,
                         ChangePasswordUseCase changePasswordUseCase,
                         ForgotPasswordUseCase forgotPasswordUseCase,
                         ResetPasswordUseCase resetPasswordUseCase,
                         ValidateTokenUseCase validateTokenUseCase,
                         RefreshTokenUseCase refreshTokenUseCase,
                         SecurityUtils securityUtils) {
        this.loginUseCase = loginUseCase;
        this.changePasswordUseCase = changePasswordUseCase;
        this.forgotPasswordUseCase = forgotPasswordUseCase;
        this.resetPasswordUseCase = resetPasswordUseCase;
        this.validateTokenUseCase = validateTokenUseCase;
        this.refreshTokenUseCase = refreshTokenUseCase;
        this.securityUtils = securityUtils;
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión", description = "Autentica un usuario con correo y contraseña")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Login exitoso"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Credenciales inválidas"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "423", description = "Usuario bloqueado")
    })
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request, 
                                                           jakarta.servlet.http.HttpServletResponse httpResponse) {
        try {
            LoginResponse response = loginUseCase.execute(request);
            
            // Configurar cookie SEGURA
            jakarta.servlet.http.Cookie cookie = new jakarta.servlet.http.Cookie("auth_token", response.getAccessToken());
            cookie.setHttpOnly(true);  // Frontend NO puede acceder
            cookie.setSecure(cookieSecure);
            cookie.setPath("/");
            cookie.setDomain(cookieDomain);
            cookie.setMaxAge(28800); // 8 horas
            cookie.setAttribute("SameSite", "Strict"); // Protección CSRF
            httpResponse.addCookie(cookie);
            
            return ResponseEntity.ok(ApiResponse.success("Login exitoso", response));
        } catch (Exception e) {
            return ResponseEntity.status(401).body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/change-password")
    @Operation(summary = "Cambiar contraseña", description = "Cambia la contraseña del usuario autenticado",
               security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Contraseña cambiada exitosamente"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Contraseña actual incorrecta"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No autenticado")
    })
    public ResponseEntity<ApiResponse<Void>> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        try {
            String userId = securityUtils.getCurrentUserId();
            changePasswordUseCase.execute(userId, request.getCurrentPassword(), request.getNewPassword());
            return ResponseEntity.ok(ApiResponse.success("Contraseña cambiada exitosamente", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/forgot-password")
    @Operation(summary = "Recuperar contraseña", description = "Envía código OTP para recuperación de contraseña")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Código enviado exitosamente"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    public ResponseEntity<ApiResponse<Void>> forgotPassword(
            @Parameter(description = "Correo electrónico del usuario") 
            @RequestParam String email) {
        try {
            System.out.println("AuthController - Email recibido: '" + email + "'");
            
            // Sanitizar email - remover prefijo mailto: si existe
            String cleanEmail = email;
            if (email.startsWith("mailto:")) {
                cleanEmail = email.substring(7);
                System.out.println("AuthController - Removido prefijo mailto:, nuevo email: '" + cleanEmail + "'");
            }
            // URL decode si es necesario
            cleanEmail = java.net.URLDecoder.decode(cleanEmail, "UTF-8");
            System.out.println("AuthController - Email final después de sanitización: '" + cleanEmail + "'");
            
            forgotPasswordUseCase.execute(cleanEmail);
            return ResponseEntity.ok(ApiResponse.success("Código de recuperación enviado", null));
        } catch (Exception e) {
            System.out.println("AuthController - Error en forgot-password: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/reset-password")
    @Operation(summary = "Restablecer contraseña", description = "Restablece la contraseña usando código OTP")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Contraseña restablecida exitosamente"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Código OTP inválido")
    })
    public ResponseEntity<ApiResponse<Void>> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        try {
            resetPasswordUseCase.execute(request.getEmail(), request.getOtpCode(), request.getNewPassword());
            return ResponseEntity.ok(ApiResponse.success("Contraseña restablecida exitosamente", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/logout")
    @Operation(summary = "Cerrar sesión", description = "Cierra la sesión del usuario y elimina la cookie")
    public ResponseEntity<ApiResponse<Void>> logout(jakarta.servlet.http.HttpServletResponse httpResponse) {
        // Eliminar cookie
        jakarta.servlet.http.Cookie cookie = new jakarta.servlet.http.Cookie("auth_token", "");
        cookie.setHttpOnly(true);
        cookie.setSecure(cookieSecure);
        cookie.setPath("/");
        cookie.setDomain(cookieDomain);
        cookie.setMaxAge(0); // Eliminar inmediatamente
        httpResponse.addCookie(cookie);
        
        return ResponseEntity.ok(ApiResponse.success("Logout exitoso", null));
    }

    @GetMapping("/validate")
    @Operation(summary = "Validar token", description = "Valida si el token de acceso es válido",
               security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Token válido"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Token inválido")
    })
    public ResponseEntity<ApiResponse<Boolean>> validateToken(
            @Parameter(description = "Token JWT a validar") 
            @RequestHeader("Authorization") String authHeader) {
        try {
            if (!authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body(ApiResponse.error("Formato de token inválido. Debe ser 'Bearer <token>'"));
            }
            
            String token = authHeader.substring(7); // Remove "Bearer "
            if (token.trim().isEmpty()) {
                return ResponseEntity.status(401).body(ApiResponse.error("Token vacío"));
            }
            
            boolean isValid = validateTokenUseCase.execute(token);
            return ResponseEntity.ok(ApiResponse.success("Token validado", isValid));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(400).body(ApiResponse.error("Formato de token inválido: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(401).body(ApiResponse.error("Token inválido o expirado"));
        }
    }

    @PostMapping("/refresh")
    @Operation(summary = "Renovar token", description = "Renueva el token de acceso usando refresh token",
               security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Token renovado exitosamente"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Refresh token inválido")
    })
    public ResponseEntity<ApiResponse<LoginResponse>> refreshToken(
            @Parameter(description = "Refresh token") 
            @RequestParam String refreshToken) {
        try {
            LoginResponse response = refreshTokenUseCase.execute(refreshToken);
            return ResponseEntity.ok(ApiResponse.success("Token renovado exitosamente", response));
        } catch (Exception e) {
            return ResponseEntity.status(401).body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/permissions")
    @Operation(summary = "Obtener permisos", description = "Obtiene los permisos del usuario autenticado",
               security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Permisos obtenidos exitosamente"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No autenticado")
    })
    public ResponseEntity<ApiResponse<Object>> getPermissions() {
        try {
            Object userInfo = Map.of(
                "userId", securityUtils.getCurrentUserId(),
                "email", securityUtils.getCurrentUserEmail(),
                "roles", securityUtils.getCurrentUserRoles(),
                "permissions", securityUtils.getCurrentUserPermissions()
            );
            return ResponseEntity.ok(ApiResponse.success("Información del usuario", userInfo));
        } catch (Exception e) {
            return ResponseEntity.status(401).body(ApiResponse.error("No autenticado"));
        }
    }

    @GetMapping("/debug-hash")
    @Operation(summary = "Debug hash de contraseña", description = "Genera hash BCrypt y valida contraseña (solo para desarrollo)")
    public ResponseEntity<ApiResponse<Object>> debugHash(
            @Parameter(description = "Contraseña a hashear y validar", required = true)
            @RequestParam String password) {
        org.springframework.security.crypto.password.PasswordEncoder encoder = 
            new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder();
        String hash = encoder.encode(password);
        boolean matches = encoder.matches(password, "$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKXIGAcPNi4jS5.kaPV2UyKZzuAi");
        return ResponseEntity.ok(ApiResponse.success("Debug info", Map.of(
            "newHash", hash,
            "matches", matches
        )));
    }
}