package com.cobrojuridico.auth.domain.repositories;

import com.cobrojuridico.auth.domain.entities.Permiso;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio de dominio para la entidad Permiso.
 * 
 * @author Equipo de Desarrollo
 * @version 1.0.0
 */
public interface PermisoRepository {

    Optional<Permiso> findById(String idPermiso);
    
    Optional<Permiso> findByNombrePermiso(String nombrePermiso);
    
    List<Permiso> findAllActive();
    
    List<Permiso> findByUsuarioId(String idUsuario);
    
    List<Permiso> findByRolId(String idRol);
    
    List<Permiso> findByRecursoAndAccion(String recurso, String accion);
    
    Permiso save(Permiso permiso);
    
    void deleteById(String idPermiso);
}