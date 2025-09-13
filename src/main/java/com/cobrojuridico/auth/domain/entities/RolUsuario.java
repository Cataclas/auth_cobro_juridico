package com.cobrojuridico.auth.domain.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entidad de dominio que representa la asignación de roles a usuarios.
 * 
 * @author Equipo de Desarrollo
 * @version 1.0.0
 */
@Entity
@Table(name = "roles_usuario")
public class RolUsuario {

    @Id
    @Column(name = "id_rol_usuario", length = 36)
    private String idRolUsuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_rol", nullable = false)
    private Rol rol;

    @Column(name = "fec_asignacion")
    private LocalDateTime fechaAsignacion;

    @Column(name = "fec_vencimiento")
    private LocalDateTime fechaVencimiento;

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
    public RolUsuario() {
        this.idRolUsuario = UUID.randomUUID().toString();
        this.fechaCreacion = LocalDateTime.now();
        this.fechaAsignacion = LocalDateTime.now();
    }

    public RolUsuario(Usuario usuario, Rol rol, String usuarioCreacion) {
        this();
        this.usuario = usuario;
        this.rol = rol;
        this.usuarioCreacion = usuarioCreacion;
    }

    public RolUsuario(Usuario usuario, Rol rol, LocalDateTime fechaVencimiento, String usuarioCreacion) {
        this(usuario, rol, usuarioCreacion);
        this.fechaVencimiento = fechaVencimiento;
    }

    // Métodos de negocio
    public boolean estaActivo() {
        return 'S' == this.activo;
    }

    public boolean estaVencido() {
        return this.fechaVencimiento != null && LocalDateTime.now().isAfter(this.fechaVencimiento);
    }

    public boolean esValido() {
        return estaActivo() && !estaVencido();
    }

    public void activar() {
        this.activo = 'S';
    }

    public void desactivar() {
        this.activo = 'N';
    }

    // Getters y Setters
    public String getIdRolUsuario() {
        return idRolUsuario;
    }

    public void setIdRolUsuario(String idRolUsuario) {
        this.idRolUsuario = idRolUsuario;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }

    public LocalDateTime getFechaAsignacion() {
        return fechaAsignacion;
    }

    public void setFechaAsignacion(LocalDateTime fechaAsignacion) {
        this.fechaAsignacion = fechaAsignacion;
    }

    public LocalDateTime getFechaVencimiento() {
        return fechaVencimiento;
    }

    public void setFechaVencimiento(LocalDateTime fechaVencimiento) {
        this.fechaVencimiento = fechaVencimiento;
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