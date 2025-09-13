package com.cobrojuridico.auth.infrastructure.persistence;

import com.cobrojuridico.auth.domain.entities.Rol;
import com.cobrojuridico.auth.domain.repositories.RolRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Implementación del repositorio de dominio Rol usando JPA.
 * 
 * @author Equipo de Desarrollo
 * @version 1.0.0
 */
@Component
public class RolRepositoryImpl implements RolRepository {

    private final RolJpaRepository jpaRepository;

    @Autowired
    public RolRepositoryImpl(RolJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<Rol> findById(String idRol) {
        return jpaRepository.findById(idRol)
                .filter(rol -> 'S' == rol.getActivo());
    }

    @Override
    public Optional<Rol> findByNombreRol(String nombreRol) {
        return jpaRepository.findByNombreRolAndActivo(nombreRol, 'S');
    }

    @Override
    public List<Rol> findAllActive() {
        return jpaRepository.findAllActive();
    }

    @Override
    public boolean existsByNombreRol(String nombreRol) {
        return jpaRepository.existsByNombreRol(nombreRol);
    }

    @Override
    public Rol save(Rol rol) {
        return jpaRepository.save(rol);
    }

    @Override
    public void deleteById(String idRol) {
        jpaRepository.findById(idRol).ifPresent(rol -> {
            rol.setActivo('N');
            jpaRepository.save(rol);
        });
    }

    @Override
    public List<Rol> findByUsuarioId(String idUsuario) {
        return jpaRepository.findByUsuarioId(idUsuario);
    }
}