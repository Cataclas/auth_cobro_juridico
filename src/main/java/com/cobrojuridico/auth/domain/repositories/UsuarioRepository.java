package com.cobrojuridico.auth.domain.repositories;

import com.cobrojuridico.auth.domain.entities.Usuario;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio de dominio para la entidad Usuario.
 * Define las operaciones de persistencia necesarias para el dominio.
 * 
 * @author Equipo de Desarrollo
 * @version 1.0.0
 */
public interface UsuarioRepository {

    /**
     * Busca un usuario por su correo electrónico.
     * 
     * @param correoElectronico el correo electrónico del usuario
     * @return Optional con el usuario si existe, vacío si no existe
     */
    Optional<Usuario> findByCorreoElectronico(String correoElectronico);

    /**
     * Busca un usuario por su ID.
     * 
     * @param idUsuario el ID del usuario
     * @return Optional con el usuario si existe, vacío si no existe
     */
    Optional<Usuario> findById(String idUsuario);

    /**
     * Busca usuarios activos.
     * 
     * @return lista de usuarios activos
     */
    List<Usuario> findByActivoAndBloqueado(Character activo, Character bloqueado);

    /**
     * Busca todos los usuarios activos.
     * 
     * @return lista de usuarios activos
     */
    List<Usuario> findAllActive();

    /**
     * Verifica si existe un usuario con el correo electrónico dado.
     * 
     * @param correoElectronico el correo electrónico a verificar
     * @return true si existe, false si no existe
     */
    boolean existsByCorreoElectronico(String correoElectronico);

    /**
     * Guarda un usuario.
     * 
     * @param usuario el usuario a guardar
     * @return el usuario guardado
     */
    Usuario save(Usuario usuario);

    /**
     * Elimina un usuario (desactivación lógica).
     * 
     * @param idUsuario el ID del usuario a eliminar
     */
    void deleteById(String idUsuario);

    /**
     * Busca usuarios por nombre o apellido (búsqueda parcial).
     * 
     * @param termino el término de búsqueda
     * @return lista de usuarios que coinciden con el término
     */
    List<Usuario> findByNombresContainingOrApellidosContaining(String termino);

    /**
     * Cuenta el número de usuarios activos.
     * 
     * @return número de usuarios activos
     */
    long countActiveUsers();

    /**
     * Busca usuarios con intentos fallidos mayor al límite.
     * 
     * @param maxIntentos número máximo de intentos permitidos
     * @return lista de usuarios con intentos fallidos excedidos
     */
    List<Usuario> findUsersWithExceededFailedAttempts(int maxIntentos);
}