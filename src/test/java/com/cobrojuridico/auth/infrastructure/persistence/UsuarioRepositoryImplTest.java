package com.cobrojuridico.auth.infrastructure.persistence;

import com.cobrojuridico.auth.domain.entities.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioRepositoryImplTest {

    @Mock
    private UsuarioJpaRepository jpaRepository;

    @InjectMocks
    private UsuarioRepositoryImpl usuarioRepository;

    private Usuario usuario;

    @BeforeEach
    void setUp() {
        usuario = new Usuario("Juan", "Pérez", "juan@test.com", "hashedPassword", "admin");
    }

    @Test
    void findByCorreoElectronico_ExistingUser_ReturnsUser() {
        when(jpaRepository.findByCorreoElectronicoAndActivo("juan@test.com", 'S'))
                .thenReturn(Optional.of(usuario));

        Optional<Usuario> result = usuarioRepository.findByCorreoElectronico("juan@test.com");

        assertTrue(result.isPresent());
        assertEquals(usuario, result.get());
    }

    @Test
    void save_ValidUser_ReturnsSavedUser() {
        when(jpaRepository.save(usuario)).thenReturn(usuario);

        Usuario result = usuarioRepository.save(usuario);

        assertEquals(usuario, result);
        verify(jpaRepository).save(usuario);
    }

    @Test
    void deleteById_ExistingUser_DeactivatesUser() {
        when(jpaRepository.findById("user123")).thenReturn(Optional.of(usuario));
        when(jpaRepository.save(any(Usuario.class))).thenReturn(usuario);

        usuarioRepository.deleteById("user123");

        assertEquals('N', usuario.getActivo());
        verify(jpaRepository).save(usuario);
    }

    @Test
    void existsByCorreoElectronico_ExistingEmail_ReturnsTrue() {
        when(jpaRepository.existsByCorreoElectronico("juan@test.com")).thenReturn(true);

        boolean result = usuarioRepository.existsByCorreoElectronico("juan@test.com");

        assertTrue(result);
    }
}