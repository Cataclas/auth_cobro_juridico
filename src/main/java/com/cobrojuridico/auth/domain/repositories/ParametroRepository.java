package com.cobrojuridico.auth.domain.repositories;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio de dominio para parámetros del sistema.
 * 
 * @author Equipo de Desarrollo
 * @version 1.0.0
 */
public interface ParametroRepository {

    Optional<String> findValueByKey(String categoria, String nombreParametro);
    
    List<String> findValuesByCategory(String categoria);
    
    void updateValue(String categoria, String nombreParametro, String valor);
}