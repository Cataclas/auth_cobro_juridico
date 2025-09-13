package com.cobrojuridico.auth.application.usecases;

import com.cobrojuridico.auth.application.dtos.CreateUserRequest;
import com.cobrojuridico.auth.application.ports.NotificationService;
import com.cobrojuridico.auth.application.ports.PasswordService;
import com.cobrojuridico.auth.domain.entities.Rol;
import com.cobrojuridico.auth.domain.entities.Usuario;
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
class CreateUserUseCaseTest {

    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private RolRepository rolRepository;
    @Mock
    private PasswordService passwordService;
    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private CreateUserUseCase createUserUseCase;

    private CreateUserRequest request;
    private Rol rol;

    @BeforeEach
    void setUp() {
        request = new CreateUserRequest("Juan", "Pérez", "juan@test.com", List.of("USER"));
        rol = new Rol("USER", "Usuario básico", "admin");
    }

    @Test
    void execute_ValidRequest_CreatesUser() {
        when(usuarioRepository.existsByCorreoElectronico("juan@test.com")).thenReturn(false);
        when(passwordService.generateTemporaryPassword()).thenReturn("temp123");
        when(passwordService.hashPassword("temp123")).thenReturn("hashedTemp123");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(rolRepository.findByNombreRol("USER")).thenReturn(Optional.of(rol));
        when(notificationService.sendWelcomeEmail(anyString(), anyString(), anyString())).thenReturn(true);

        String userId = createUserUseCase.execute(request, "admin");

        assertNotNull(userId);
        verify(usuarioRepository, times(2)).save(any(Usuario.class));
        verify(notificationService).sendWelcomeEmail(eq("juan@test.com"), anyString(), eq("temp123"));
    }

    @Test
    void execute_ExistingEmail_ThrowsException() {
        when(usuarioRepository.existsByCorreoElectronico("juan@test.com")).thenReturn(true);

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> createUserUseCase.execute(request, "admin"));
        assertEquals("Ya existe un usuario con este correo electrónico", exception.getMessage());
    }

    @Test
    void execute_InvalidRole_ThrowsException() {
        when(usuarioRepository.existsByCorreoElectronico("juan@test.com")).thenReturn(false);
        when(passwordService.generateTemporaryPassword()).thenReturn("temp123");
        when(passwordService.hashPassword("temp123")).thenReturn("hashedTemp123");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(rolRepository.findByNombreRol("USER")).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> createUserUseCase.execute(request, "admin"));
        assertEquals("Rol no encontrado: USER", exception.getMessage());
    }
}