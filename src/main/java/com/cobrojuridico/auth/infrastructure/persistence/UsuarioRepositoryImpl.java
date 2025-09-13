package com.cobrojuridico.auth.infrastructure.persistence;

import com.cobrojuridico.auth.domain.entities.Usuario;
import com.cobrojuridico.auth.domain.repositories.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Implementación del repositorio de dominio Usuario usando JPA.
 * 
 * @author Equipo de Desarrollo
 * @version 1.0.0
 */
@Component
public class UsuarioRepositoryImpl implements UsuarioRepository {

    private final UsuarioJpaRepository jpaRepository;

    @Autowired
    public UsuarioRepositoryImpl(UsuarioJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<Usuario> findByCorreoElectronico(String correoElectronico) {
        return jpaRepository.findByCorreoElectronicoAndActivo(correoElectronico, 'S');
    }

    @Override
    public Optional<Usuario> findById(String idUsuario) {
        return jpaRepository.findById(idUsuario)
                .filter(usuario -> 'S' == usuario.getActivo());
    }

    @Override
    public List<Usuario> findByActivoAndBloqueado(Character activo, Character bloqueado) {
        return jpaRepository.findByActivoAndBloqueado(activo, bloqueado);
    }

    @Override
    public List<Usuario> findAllActive() {
        return jpaRepository.findAllActive();
    }

    @Override
    public boolean existsByCorreoElectronico(String correoElectronico) {
        return jpaRepository.existsByCorreoElectronico(correoElectronico);
    }

    @Override
    public Usuario save(Usuario usuario) {
        return jpaRepository.save(usuario);
    }

    @Override
    public void deleteById(String idUsuario) {
        jpaRepository.findById(idUsuario).ifPresent(usuario -> {
            usuario.setActivo('N');
            jpaRepository.save(usuario);
        });
    }

    @Override
    public List<Usuario> findByNombresContainingOrApellidosContaining(String termino) {
        return jpaRepository.findByNombresContainingOrApellidosContaining(termino);
    }

    @Override
    public long countActiveUsers() {
        return jpaRepository.countActiveUsers();
    }

    @Override
    public List<Usuario> findUsersWithExceededFailedAttempts(int maxIntentos) {
        return jpaRepository.findUsersWithExceededFailedAttempts(maxIntentos);
    }
}