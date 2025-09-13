package com.cobrojuridico.auth.domain.repositories;

import com.cobrojuridico.auth.domain.entities.Rol;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio de dominio para la entidad Rol.
 * 
 * @author Equipo de Desarrollo
 * @version 1.0.0
 */
public interface RolRepository {

    Optional<Rol> findById(String idRol);
    
    Optional<Rol> findByNombreRol(String nombreRol);
    
    List<Rol> findAllActive();
    
    boolean existsByNombreRol(String nombreRol);
    
    Rol save(Rol rol);
    
    void deleteById(String idRol);
    
    List<Rol> findByUsuarioId(String idUsuario);
}