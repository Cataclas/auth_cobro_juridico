package com.cobrojuridico.auth.domain.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Entidad de dominio que representa un rol del sistema.
 * 
 * @author Equipo de Desarrollo
 * @version 1.0.0
 */
@Entity
@Table(name = "roles")
public class Rol {

    @Id
    @Column(name = "id_rol", length = 36)
    private String idRol;

    @NotBlank(message = "El nombre del rol es obligatorio")
    @Size(max = 100, message = "El nombre del rol no puede exceder 100 caracteres")
    @Column(name = "nombre_rol", nullable = false, unique = true, length = 100)
    private String nombreRol;

    @Size(max = 200, message = "La descripción no puede exceder 200 caracteres")
    @Column(name = "descripcion", length = 200)
    private String descripcion;

    // Campos de auditoría
    @Column(name = "fec_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @NotBlank(message = "El usuario de creación es obligatorio")
    @Size(max = 50, message = "El usuario de creación no puede exceder 50 caracteres")
    @Column(name = "usuario_creacion", nullable = false, length = 50)
    private String usuarioCreacion;

    @Column(name = "fec_modificacion")
    private LocalDateTime fechaModificacion;

    @Size(max = 50, message = "El usuario de modificación no puede exceder 50 caracteres")
    @Column(name = "usuario_modificacion", length = 50)
    private String usuarioModificacion;

    @Column(name = "activo", length = 1)
    private Character activo = 'S';

    // Relaciones
    @OneToMany(mappedBy = "rol", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<RolUsuario> usuarios = new HashSet<>();

    @OneToMany(mappedBy = "rol", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<RolPermiso> permisos = new HashSet<>();

    // Constructores
    public Rol() {
        this.idRol = UUID.randomUUID().toString();
        this.fechaCreacion = LocalDateTime.now();
    }

    public Rol(String nombreRol, String descripcion, String usuarioCreacion) {
        this();
        this.nombreRol = nombreRol;
        this.descripcion = descripcion;
        this.usuarioCreacion = usuarioCreacion;
    }

    // Métodos de negocio
    public boolean estaActivo() {
        return 'S' == this.activo;
    }

    public void activar() {
        this.activo = 'S';
    }

    public void desactivar() {
        this.activo = 'N';
    }

    // Getters y Setters
    public String getIdRol() {
        return idRol;
    }

    public void setIdRol(String idRol) {
        this.idRol = idRol;
    }

    public String getNombreRol() {
        return nombreRol;
    }

    public void setNombreRol(String nombreRol) {
        this.nombreRol = nombreRol;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public String getUsuarioCreacion() {
        return usuarioCreacion;
    }

    public void setUsuarioCreacion(String usuarioCreacion) {
        this.usuarioCreacion = usuarioCreacion;
    }

    public LocalDateTime getFechaModificacion() {
        return fechaModificacion;
    }

    public void setFechaModificacion(LocalDateTime fechaModificacion) {
        this.fechaModificacion = fechaModificacion;
    }

    public String getUsuarioModificacion() {
        return usuarioModificacion;
    }

    public void setUsuarioModificacion(String usuarioModificacion) {
        this.usuarioModificacion = usuarioModificacion;
    }

    public Character getActivo() {
        return activo;
    }

    public void setActivo(Character activo) {
        this.activo = activo;
    }

    public Set<RolUsuario> getUsuarios() {
        return usuarios;
    }

    public void setUsuarios(Set<RolUsuario> usuarios) {
        this.usuarios = usuarios;
    }

    public Set<RolPermiso> getPermisos() {
        return permisos;
    }

    public void setPermisos(Set<RolPermiso> permisos) {
        this.permisos = permisos;
    }

    @PreUpdate
    public void preUpdate() {
        this.fechaModificacion = LocalDateTime.now();
    }
}