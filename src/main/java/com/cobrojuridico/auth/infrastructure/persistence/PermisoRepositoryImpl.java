package com.cobrojuridico.auth.infrastructure.persistence;

import com.cobrojuridico.auth.domain.entities.Permiso;
import com.cobrojuridico.auth.domain.repositories.PermisoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Implementación del repositorio de dominio Permiso usando JPA.
 * 
 * @author Equipo de Desarrollo
 * @version 1.0.0
 */
@Component
public class PermisoRepositoryImpl implements PermisoRepository {

    private final PermisoJpaRepository jpaRepository;

    @Autowired
    public PermisoRepositoryImpl(PermisoJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<Permiso> findById(String idPermiso) {
        return jpaRepository.findById(idPermiso)
                .filter(permiso -> 'S' == permiso.getActivo());
    }

    @Override
    public Optional<Permiso> findByNombrePermiso(String nombrePermiso) {
        return jpaRepository.findByNombrePermisoAndActivo(nombrePermiso, 'S');
    }

    @Override
    public List<Permiso> findAllActive() {
        return jpaRepository.findAllActive();
    }

    @Override
    public List<Permiso> findByUsuarioId(String idUsuario) {
        return jpaRepository.findByUsuarioId(idUsuario);
    }

    @Override
    public List<Permiso> findByRolId(String idRol) {
        return jpaRepository.findByRolId(idRol);
    }

    @Override
    public List<Permiso> findByRecursoAndAccion(String recurso, String accion) {
        return jpaRepository.findByRecursoAndAccionAndActivo(recurso, accion, 'S');
    }

    @Override
    public Permiso save(Permiso permiso) {
        return jpaRepository.save(permiso);
    }

    @Override
    public void deleteById(String idPermiso) {
        jpaRepository.findById(idPermiso).ifPresent(permiso -> {
            permiso.setActivo('N');
            jpaRepository.save(permiso);
        });
    }
}