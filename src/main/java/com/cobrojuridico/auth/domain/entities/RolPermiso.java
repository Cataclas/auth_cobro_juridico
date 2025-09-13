package com.cobrojuridico.auth.domain.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entidad de dominio que representa la asignación de permisos a roles.
 * 
 * @author Equipo de Desarrollo
 * @version 1.0.0
 */
@Entity
@Table(name = "rol_permiso")
public class RolPermiso {

    @Id
    @Column(name = "id_rol_permiso", length = 36)
    private String idRolPermiso;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_permiso", nullable = false)
    private Permiso permiso;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_rol", nullable = false)
    private Rol rol;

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

    // Constructores
    public RolPermiso() {
        this.idRolPermiso = UUID.randomUUID().toString();
        this.fechaCreacion = LocalDateTime.now();
    }

    public RolPermiso(Rol rol, Permiso permiso, String usuarioCreacion) {
        this();
        this.rol = rol;
        this.permiso = permiso;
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
    public String getIdRolPermiso() {
        return idRolPermiso;
    }

    public void setIdRolPermiso(String idRolPermiso) {
        this.idRolPermiso = idRolPermiso;
    }

    public Permiso getPermiso() {
        return permiso;
    }

    public void setPermiso(Permiso permiso) {
        this.permiso = permiso;
    }

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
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

    @PreUpdate
    public void preUpdate() {
        this.fechaModificacion = LocalDateTime.now();
    }
}