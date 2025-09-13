package com.cobrojuridico.auth.domain.entities;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UsuarioTest {

    private Usuario usuario;

    @BeforeEach
    void setUp() {
        usuario = new Usuario("Juan", "Pérez", "juan@test.com", "hashedPassword", "admin");
    }

    @Test
    void constructor_CreatesUserWithDefaults() {
        assertNotNull(usuario.getIdUsuario());
        assertEquals("Juan", usuario.getNombres());
        assertEquals("Pérez", usuario.getApellidos());
        assertEquals("juan@test.com", usuario.getCorreoElectronico());
        assertEquals('N', usuario.getBloqueado());
        assertEquals('S', usuario.getActivo());
        assertEquals('S', usuario.getPrimerAcceso());
        assertEquals(0, usuario.getIntentosFallidos());
        assertNotNull(usuario.getFechaCreacion());
    }

    @Test
    void estaBloqueado_ReturnsTrueWhenBlocked() {
        usuario.setBloqueado('S');
        assertTrue(usuario.estaBloqueado());
    }

    @Test
    void estaActivo_ReturnsTrueWhenActive() {
        assertTrue(usuario.estaActivo());
        usuario.setActivo('N');
        assertFalse(usuario.estaActivo());
    }

    @Test
    void bloquear_SetsBlockedStatus() {
        usuario.bloquear("Demasiados intentos");
        assertTrue(usuario.estaBloqueado());
        assertEquals("Demasiados intentos", usuario.getMotivoBloqueo());
    }

    @Test
    void desbloquear_RemovesBlockedStatus() {
        usuario.bloquear("Test");
        usuario.incrementarIntentosFallidos();
        
        usuario.desbloquear();
        
        assertFalse(usuario.estaBloqueado());
        assertNull(usuario.getMotivoBloqueo());
        assertEquals(0, usuario.getIntentosFallidos());
    }

    @Test
    void incrementarIntentosFallidos_IncrementsCounter() {
        assertEquals(0, usuario.getIntentosFallidos());
        
        usuario.incrementarIntentosFallidos();
        assertEquals(1, usuario.getIntentosFallidos());
        assertNotNull(usuario.getFechaUltimoIntento());
        
        usuario.incrementarIntentosFallidos();
        assertEquals(2, usuario.getIntentosFallidos());
    }

    @Test
    void marcarPrimerAccesoCompletado_UpdatesFlag() {
        assertTrue(usuario.esPrimerAcceso());
        usuario.marcarPrimerAccesoCompletado();
        assertFalse(usuario.esPrimerAcceso());
    }

    @Test
    void actualizarUltimoLogin_SetsTimestamp() {
        assertNull(usuario.getFechaUltimoLogin());
        usuario.actualizarUltimoLogin();
        assertNotNull(usuario.getFechaUltimoLogin());
    }

    @Test
    void getNombreCompleto_ReturnsFullName() {
        assertEquals("Juan Pérez", usuario.getNombreCompleto());
    }
}