package com.cobrojuridico.auth.application.usecases;

import com.cobrojuridico.auth.application.dtos.CreateRolRequest;
import com.cobrojuridico.auth.domain.entities.Rol;
import com.cobrojuridico.auth.domain.repositories.RolRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Caso de uso para actualizar roles.
 */
@Service
public class UpdateRolUseCase {

    private final RolRepository rolRepository;

    @Autowired
    public UpdateRolUseCase(RolRepository rolRepository) {
        this.rolRepository = rolRepository;
    }

    public void execute(String idRol, CreateRolRequest request, String usuarioModificacion) {
        // Buscar el rol
        Rol rol = rolRepository.findById(idRol)
                .orElseThrow(() -> new RuntimeException("Rol no encontrado"));

        // Validar que no exista otro rol con el mismo nombre
        if (!rol.getNombreRol().equals(request.getNombreRol()) && 
            rolRepository.existsByNombreRol(request.getNombreRol())) {
            throw new RuntimeException("Ya existe un rol con el nombre: " + request.getNombreRol());
        }

        // Actualizar datos
        rol.setNombreRol(request.getNombreRol());
        rol.setDescripcion(request.getDescripcion());
        rol.setUsuarioModificacion(usuarioModificacion);
        rol.setFechaModificacion(LocalDateTime.now());

        // Guardar
        rolRepository.save(rol);
    }
}