package com.cobrojuridico.auth.infrastructure.persistence;

import com.cobrojuridico.auth.domain.repositories.ParametroRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Implementación del repositorio de dominio Parametro usando JPA.
 * 
 * @author Equipo de Desarrollo
 * @version 1.0.0
 */
@Component
public class ParametroRepositoryImpl implements ParametroRepository {

    private final ParametroJpaRepository jpaRepository;

    @Autowired
    public ParametroRepositoryImpl(ParametroJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<String> findValueByKey(String categoria, String nombreParametro) {
        return jpaRepository.findValueByKey(categoria, nombreParametro);
    }

    @Override
    public List<String> findValuesByCategory(String categoria) {
        return jpaRepository.findValuesByCategory(categoria);
    }

    @Override
    @Transactional
    public void updateValue(String categoria, String nombreParametro, String valor) {
        jpaRepository.updateValue(categoria, nombreParametro, valor);
    }
}