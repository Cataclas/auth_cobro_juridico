package com.cobrojuridico.auth.infrastructure.persistence;

import com.cobrojuridico.auth.domain.entities.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio JPA para la entidad Usuario.
 * 
 * @author Equipo de Desarrollo
 * @version 1.0.0
 */
@Repository
public interface UsuarioJpaRepository extends JpaRepository<Usuario, String> {

    Optional<Usuario> findByCorreoElectronicoAndActivo(String correoElectronico, Character activo);
    
    @Query("SELECT u FROM Usuario u WHERE u.activo = 'S' AND u.bloqueado = 'N'")
    List<Usuario> findAllActive();
    
    List<Usuario> findByActivoAndBloqueado(Character activo, Character bloqueado);
    
    boolean existsByCorreoElectronico(String correoElectronico);
    
    @Query("SELECT u FROM Usuario u WHERE u.activo = 'S' AND " +
           "(UPPER(u.nombres) LIKE UPPER(CONCAT('%', :termino, '%')) OR " +
           "UPPER(u.apellidos) LIKE UPPER(CONCAT('%', :termino, '%')))")
    List<Usuario> findByNombresContainingOrApellidosContaining(@Param("termino") String termino);
    
    @Query("SELECT COUNT(u) FROM Usuario u WHERE u.activo = 'S'")
    long countActiveUsers();
    
    @Query("SELECT u FROM Usuario u WHERE u.intentosFallidos > :maxIntentos AND u.activo = 'S'")
    List<Usuario> findUsersWithExceededFailedAttempts(@Param("maxIntentos") int maxIntentos);
}