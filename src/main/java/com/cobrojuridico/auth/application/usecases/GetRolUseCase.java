package com.cobrojuridico.auth.application.usecases;

import com.cobrojuridico.auth.domain.entities.Rol;
import com.cobrojuridico.auth.domain.repositories.RolRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Caso de uso para consultar roles.
 */
@Service
public class GetRolUseCase {

    private final RolRepository rolRepository;

    @Autowired
    public GetRolUseCase(RolRepository rolRepository) {
        this.rolRepository = rolRepository;
    }

    public Optional<Rol> findById(String idRol) {
        return rolRepository.findById(idRol);
    }

    public List<Rol> findAllActive() {
        return rolRepository.findAllActive();
    }

    public Optional<Rol> findByNombre(String nombreRol) {
        return rolRepository.findByNombreRol(nombreRol);
    }
}