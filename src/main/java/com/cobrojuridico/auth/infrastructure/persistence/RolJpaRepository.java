package com.cobrojuridico.auth.infrastructure.persistence;

import com.cobrojuridico.auth.domain.entities.Rol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio JPA para la entidad Rol.
 * 
 * @author Equipo de Desarrollo
 * @version 1.0.0
 */
@Repository
public interface RolJpaRepository extends JpaRepository<Rol, String> {

    Optional<Rol> findByNombreRolAndActivo(String nombreRol, Character activo);
    
    @Query("SELECT r FROM Rol r WHERE r.activo = 'S'")
    List<Rol> findAllActive();
    
    boolean existsByNombreRol(String nombreRol);
    
    @Query("SELECT r FROM Rol r JOIN r.usuarios ru JOIN ru.usuario u " +
           "WHERE u.idUsuario = :idUsuario AND ru.activo = 'S' AND r.activo = 'S'")
    List<Rol> findByUsuarioId(@Param("idUsuario") String idUsuario);
}