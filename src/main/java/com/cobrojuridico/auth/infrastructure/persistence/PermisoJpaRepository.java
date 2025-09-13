package com.cobrojuridico.auth.infrastructure.persistence;

import com.cobrojuridico.auth.domain.entities.Permiso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio JPA para la entidad Permiso.
 * 
 * @author Equipo de Desarrollo
 * @version 1.0.0
 */
@Repository
public interface PermisoJpaRepository extends JpaRepository<Permiso, String> {

    Optional<Permiso> findByNombrePermisoAndActivo(String nombrePermiso, Character activo);
    
    @Query("SELECT p FROM Permiso p WHERE p.activo = 'S'")
    List<Permiso> findAllActive();
    
    @Query("SELECT DISTINCT p FROM Permiso p " +
           "JOIN p.roles rp JOIN rp.rol r " +
           "JOIN r.usuarios ru JOIN ru.usuario u " +
           "WHERE u.idUsuario = :idUsuario AND p.activo = 'S' " +
           "AND rp.activo = 'S' AND r.activo = 'S' AND ru.activo = 'S'")
    List<Permiso> findByUsuarioId(@Param("idUsuario") String idUsuario);
    
    @Query("SELECT p FROM Permiso p JOIN p.roles rp JOIN rp.rol r " +
           "WHERE r.idRol = :idRol AND p.activo = 'S' AND rp.activo = 'S'")
    List<Permiso> findByRolId(@Param("idRol") String idRol);
    
    List<Permiso> findByRecursoAndAccionAndActivo(String recurso, String accion, Character activo);
}