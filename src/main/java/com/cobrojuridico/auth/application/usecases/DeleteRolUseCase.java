package com.cobrojuridico.auth.application.usecases;

import com.cobrojuridico.auth.domain.entities.Rol;
import com.cobrojuridico.auth.domain.repositories.RolRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Caso de uso para eliminar roles (borrado lógico).
 */
@Service
public class DeleteRolUseCase {

    private final RolRepository rolRepository;

    @Autowired
    public DeleteRolUseCase(RolRepository rolRepository) {
        this.rolRepository = rolRepository;
    }

    public void execute(String idRol) {
        // Verificar que el rol existe
        Rol rol = rolRepository.findById(idRol)
                .orElseThrow(() -> new RuntimeException("Rol no encontrado"));

        // Realizar borrado lógico
        rolRepository.deleteById(idRol);
    }
}