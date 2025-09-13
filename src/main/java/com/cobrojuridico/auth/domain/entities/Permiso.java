package com.cobrojuridico.auth.domain.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Entidad de dominio que representa un permiso del sistema.
 * 
 * @author Equipo de Desarrollo
 * @version 1.0.0
 */
@Entity
@Table(name = "permisos")
public class Permiso {

    @Id
    @Column(name = "id_permiso", length = 36)
    private String idPermiso;

    @NotBlank(message = "El nombre del permiso es obligatorio")
    @Size(max = 100, message = "El nombre del permiso no puede exceder 100 caracteres")
    @Column(name = "nombre_permiso", nullable = false, unique = true, length = 100)
    private String nombrePermiso;

    @Size(max = 200, message = "La descripción no puede exceder 200 caracteres")
    @Column(name = "descripcion", length = 200)
    private String descripcion;

    @Column(name = "id_grupo_permiso", length = 36, nullable = false)
    private String idGrupoPermiso;

    @Size(max = 100, message = "El recurso no puede exceder 100 caracteres")
    @Column(name = "recurso", length = 100)
    private String recurso;

    @Size(max = 50, message = "La acción no puede exceder 50 caracteres")
    @Column(name = "accion", length = 50)
    private String accion;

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
    @OneToMany(mappedBy = "permiso", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<RolPermiso> roles = new HashSet<>();

    // Constructores
    public Permiso() {
        this.idPermiso = UUID.randomUUID().toString();
        this.fechaCreacion = LocalDateTime.now();
    }

    public Permiso(String nombrePermiso, String descripcion, String idGrupoPermiso, 
                   String recurso, String accion, String usuarioCreacion) {
        this();
        this.nombrePermiso = nombrePermiso;
        this.descripcion = descripcion;
        this.idGrupoPermiso = idGrupoPermiso;
        this.recurso = recurso;
        this.accion = accion;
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

    public String getPermisoCompleto() {
        return this.recurso + ":" + this.accion;
    }

    // Getters y Setters
    public String getIdPermiso() {
        return idPermiso;
    }

    public void setIdPermiso(String idPermiso) {
        this.idPermiso = idPermiso;
    }

    public String getNombrePermiso() {
        return nombrePermiso;
    }

    public void setNombrePermiso(String nombrePermiso) {
        this.nombrePermiso = nombrePermiso;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getIdGrupoPermiso() {
        return idGrupoPermiso;
    }

    public void setIdGrupoPermiso(String idGrupoPermiso) {
        this.idGrupoPermiso = idGrupoPermiso;
    }

    public String getRecurso() {
        return recurso;
    }

    public void setRecurso(String recurso) {
        this.recurso = recurso;
    }

    public String getAccion() {
        return accion;
    }

    public void setAccion(String accion) {
        this.accion = accion;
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

    public Set<RolPermiso> getRoles() {
        return roles;
    }

    public void setRoles(Set<RolPermiso> roles) {
        this.roles = roles;
    }

    @PreUpdate
    public void preUpdate() {
        this.fechaModificacion = LocalDateTime.now();
    }
}