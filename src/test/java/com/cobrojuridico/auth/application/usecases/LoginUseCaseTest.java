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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoginUseCaseTest {

    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private RolRepository rolRepository;
    @Mock
    private PermisoRepository permisoRepository;
    @Mock
    private ParametroRepository parametroRepository;
    @Mock
    private PasswordService passwordService;
    @Mock
    private TokenService tokenService;

    @InjectMocks
    private LoginUseCase loginUseCase;

    private Usuario usuario;
    private LoginRequest loginRequest;

    @BeforeEach
    void setUp() {
        usuario = new Usuario("Juan", "Pérez", "juan@test.com", "hashedPassword", "admin");
        loginRequest = new LoginRequest("juan@test.com", "password123");
    }

    @Test
    void execute_ValidCredentials_ReturnsLoginResponse() {
        when(usuarioRepository.findByCorreoElectronico("juan@test.com")).thenReturn(Optional.of(usuario));
        when(passwordService.verifyPassword("password123", "hashedPassword")).thenReturn(true);
        when(rolRepository.findByUsuarioId(anyString())).thenReturn(List.of());
        when(permisoRepository.findByUsuarioId(anyString())).thenReturn(List.of());
        when(tokenService.generateAccessToken(anyString(), anyString(), anyList(), anyList()))
                .thenReturn("access-token");
        when(tokenService.generateRefreshToken(anyString())).thenReturn("refresh-token");

        LoginResponse response = loginUseCase.execute(loginRequest);

        assertNotNull(response);
        assertEquals("access-token", response.getAccessToken());
        assertEquals("refresh-token", response.getRefreshToken());
        verify(usuarioRepository).save(usuario);
    }

    @Test
    void execute_UserNotFound_ThrowsException() {
        when(usuarioRepository.findByCorreoElectronico("juan@test.com")).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, 
                () -> loginUseCase.execute(loginRequest));
        assertEquals("Credenciales inválidas", exception.getMessage());
    }

    @Test
    void execute_UserBlocked_ThrowsException() {
        usuario.bloquear("Demasiados intentos fallidos");
        when(usuarioRepository.findByCorreoElectronico("juan@test.com")).thenReturn(Optional.of(usuario));

        RuntimeException exception = assertThrows(RuntimeException.class, 
                () -> loginUseCase.execute(loginRequest));
        assertTrue(exception.getMessage().contains("Usuario bloqueado"));
    }

    @Test
    void execute_InvalidPassword_IncrementsFailedAttempts() {
        when(usuarioRepository.findByCorreoElectronico("juan@test.com")).thenReturn(Optional.of(usuario));
        when(passwordService.verifyPassword("password123", "hashedPassword")).thenReturn(false);
        when(parametroRepository.findValueByKey("AUTH", "MAX_LOGIN_ATTEMPTS")).thenReturn(Optional.of("3"));

        assertThrows(RuntimeException.class, () -> loginUseCase.execute(loginRequest));
        assertEquals(1, usuario.getIntentosFallidos());
        verify(usuarioRepository).save(usuario);
    }
}