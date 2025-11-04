package com.cobrojuridico.auth.application.usecases;

import com.cobrojuridico.auth.application.dtos.CreateRolRequest;
import com.cobrojuridico.auth.domain.entities.Rol;
import com.cobrojuridico.auth.domain.repositories.RolRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Caso de uso para crear roles.
 */
@Service
public class CreateRolUseCase {

    private final RolRepository rolRepository;

    @Autowired
    public CreateRolUseCase(RolRepository rolRepository) {
        this.rolRepository = rolRepository;
    }

    public String execute(CreateRolRequest request, String usuarioCreacion) {
        // Validar que no exista un rol con el mismo nombre
        if (rolRepository.existsByNombreRol(request.getNombreRol())) {
            throw new RuntimeException("Ya existe un rol con el nombre: " + request.getNombreRol());
        }

        // Crear el rol
        Rol rol = new Rol(request.getNombreRol(), request.getDescripcion(), usuarioCreacion);
        
        // Guardar
        Rol rolGuardado = rolRepository.save(rol);
        
        return rolGuardado.getIdRol();
    }
}