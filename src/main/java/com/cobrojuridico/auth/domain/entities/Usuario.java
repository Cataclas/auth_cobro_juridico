package com.cobrojuridico.auth.domain.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Entidad de dominio que representa un usuario del sistema.
 * 
 * @author Equipo de Desarrollo
 * @version 1.0.0
 */
@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @Column(name = "id_usuario", length = 36)
    private String idUsuario;

    @NotBlank(message = "Los nombres son obligatorios")
    @Size(max = 100, message = "Los nombres no pueden exceder 100 caracteres")
    @Column(name = "nombres", nullable = false, length = 100)
    private String nombres;

    @NotBlank(message = "Los apellidos son obligatorios")
    @Size(max = 100, message = "Los apellidos no pueden exceder 100 caracteres")
    @Column(name = "apellidos", nullable = false, length = 100)
    private String apellidos;

    @Email(message = "El correo electrónico debe tener un formato válido")
    @NotBlank(message = "El correo electrónico es obligatorio")
    @Size(max = 100, message = "El correo electrónico no puede exceder 100 caracteres")
    @Column(name = "correo_electronico", nullable = false, unique = true, length = 100)
    private String correoElectronico;

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(max = 200, message = "El hash de la contraseña no puede exceder 200 caracteres")
    @Column(name = "hash_contrasenia", nullable = false, length = 200)
    private String hashContrasenia;

    @Column(name = "bloqueado", length = 1)
    private Character bloqueado = 'N';

    @Column(name = "fec_ultimo_login")
    private LocalDateTime fechaUltimoLogin;

    @Size(max = 200, message = "El motivo de bloqueo no puede exceder 200 caracteres")
    @Column(name = "motivo_bloqueo", length = 200)
    private String motivoBloqueo;

    @Column(name = "intentos_fallidos")
    private Integer intentosFallidos = 0;

    @Column(name = "fec_ultimo_intento")
    private LocalDateTime fechaUltimoIntento;

    @Column(name = "primer_acceso", length = 1)
    private Character primerAcceso = 'S';

    @Column(name = "fec_expiracion_password", nullable = true)
    private LocalDateTime fechaExpiracionPassword;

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
    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<RolUsuario> roles = new HashSet<>();

    // Constructores
    public Usuario() {
        this.idUsuario = UUID.randomUUID().toString();
        this.fechaCreacion = LocalDateTime.now();
    }

    public Usuario(String nombres, String apellidos, String correoElectronico, 
                   String hashContrasenia, String usuarioCreacion) {
        this();
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.correoElectronico = correoElectronico;
        this.hashContrasenia = hashContrasenia;
        this.usuarioCreacion = usuarioCreacion;
    }

    // Métodos de negocio
    public boolean estaBloqueado() {
        return 'S' == this.bloqueado;
    }

    public boolean estaActivo() {
        return 'S' == this.activo;
    }

    public boolean esPrimerAcceso() {
        return 'S' == this.primerAcceso;
    }

    public void bloquear(String motivo) {
        this.bloqueado = 'S';
        this.motivoBloqueo = motivo;
    }

    public void desbloquear() {
        this.bloqueado = 'N';
        this.motivoBloqueo = null;
        this.intentosFallidos = 0;
    }

    public void incrementarIntentosFallidos() {
        this.intentosFallidos = (this.intentosFallidos == null) ? 1 : this.intentosFallidos + 1;
        this.fechaUltimoIntento = LocalDateTime.now();
    }

    public void reiniciarIntentosFallidos() {
        this.intentosFallidos = 0;
        this.fechaUltimoIntento = null;
    }

    public void marcarPrimerAccesoCompletado() {
        this.primerAcceso = 'N';
    }

    public void actualizarUltimoLogin() {
        this.fechaUltimoLogin = LocalDateTime.now();
    }

    public String getNombreCompleto() {
        return this.nombres + " " + this.apellidos;
    }

    // Getters y Setters
    public String getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(String idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getCorreoElectronico() {
        return correoElectronico;
    }

    public void setCorreoElectronico(String correoElectronico) {
        this.correoElectronico = correoElectronico;
    }

    public String getHashContrasenia() {
        return hashContrasenia;
    }

    public void setHashContrasenia(String hashContrasenia) {
        this.hashContrasenia = hashContrasenia;
    }

    public Character getBloqueado() {
        return bloqueado;
    }

    public void setBloqueado(Character bloqueado) {
        this.bloqueado = bloqueado;
    }

    public LocalDateTime getFechaUltimoLogin() {
        return fechaUltimoLogin;
    }

    public void setFechaUltimoLogin(LocalDateTime fechaUltimoLogin) {
        this.fechaUltimoLogin = fechaUltimoLogin;
    }

    public String getMotivoBloqueo() {
        return motivoBloqueo;
    }

    public void setMotivoBloqueo(String motivoBloqueo) {
        this.motivoBloqueo = motivoBloqueo;
    }

    public Integer getIntentosFallidos() {
        return intentosFallidos;
    }

    public void setIntentosFallidos(Integer intentosFallidos) {
        this.intentosFallidos = intentosFallidos;
    }

    public LocalDateTime getFechaUltimoIntento() {
        return fechaUltimoIntento;
    }

    public void setFechaUltimoIntento(LocalDateTime fechaUltimoIntento) {
        this.fechaUltimoIntento = fechaUltimoIntento;
    }

    public Character getPrimerAcceso() {
        return primerAcceso;
    }

    public void setPrimerAcceso(Character primerAcceso) {
        this.primerAcceso = primerAcceso;
    }

    public LocalDateTime getFechaExpiracionPassword() {
        return fechaExpiracionPassword;
    }

    public void setFechaExpiracionPassword(LocalDateTime fechaExpiracionPassword) {
        this.fechaExpiracionPassword = fechaExpiracionPassword;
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

    public Set<RolUsuario> getRoles() {
        return roles;
    }

    public void setRoles(Set<RolUsuario> roles) {
        this.roles = roles;
    }

    @PreUpdate
    public void preUpdate() {
        this.fechaModificacion = LocalDateTime.now();
    }
}