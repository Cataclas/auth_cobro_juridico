package com.cobrojuridico.auth.infrastructure.persistence;

import com.cobrojuridico.auth.domain.entities.Parametro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio JPA para parámetros del sistema.
 * 
 * @author Equipo de Desarrollo
 * @version 1.0.0
 */
@Repository
public interface ParametroJpaRepository extends JpaRepository<Parametro, String> {

    @Query(value = "SELECT valor_parametro FROM parametros " +
                   "WHERE categoria = :categoria AND nombre_parametro = :nombreParametro " +
                   "AND activo = 'S'", nativeQuery = true)
    Optional<String> findValueByKey(@Param("categoria") String categoria, 
                                   @Param("nombreParametro") String nombreParametro);
    
    @Query(value = "SELECT valor_parametro FROM parametros " +
                   "WHERE categoria = :categoria AND activo = 'S'", nativeQuery = true)
    List<String> findValuesByCategory(@Param("categoria") String categoria);
    
    @Modifying
    @Query(value = "UPDATE parametros SET valor_parametro = :valor, " +
                   "fec_modificacion = SYSDATE, usuario_modificacion = 'SYSTEM' " +
                   "WHERE categoria = :categoria AND nombre_parametro = :nombreParametro", 
           nativeQuery = true)
    void updateValue(@Param("categoria") String categoria, 
                    @Param("nombreParametro") String nombreParametro, 
                    @Param("valor") String valor);
}