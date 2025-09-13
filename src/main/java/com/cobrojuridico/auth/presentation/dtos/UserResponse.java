package com.cobrojuridico.auth.presentation.dtos;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO para respuesta de información de usuario.
 * 
 * @author Equipo de Desarrollo
 * @version 1.0.0
 */
@Schema(description = "Información de usuario")
public class UserResponse {

    @Schema(description = "ID único del usuario")
    private String id;

    @Schema(description = "Nombres del usuario")
    private String nombres;

    @Schema(description = "Apellidos del usuario")
    private String apellidos;

    @Schema(description = "Correo electrónico")
    private String correoElectronico;

    @Schema(description = "Indica si el usuario está bloqueado")
    private boolean bloqueado;

    @Schema(description = "Fecha del último login")
    private LocalDateTime fechaUltimoLogin;

    @Schema(description = "Indica si es el primer acceso")
    private boolean primerAcceso;

    @Schema(description = "Roles asignados al usuario")
    private List<String> roles;

    @Schema(description = "Fecha de creación")
    private LocalDateTime fechaCreacion;

    @Schema(description = "Indica si el usuario está activo")
    private boolean activo;

    public UserResponse() {}

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public boolean isBloqueado() {
        return bloqueado;
    }

    public void setBloqueado(boolean bloqueado) {
        this.bloqueado = bloqueado;
    }

    public LocalDateTime getFechaUltimoLogin() {
        return fechaUltimoLogin;
    }

    public void setFechaUltimoLogin(LocalDateTime fechaUltimoLogin) {
        this.fechaUltimoLogin = fechaUltimoLogin;
    }

    public boolean isPrimerAcceso() {
        return primerAcceso;
    }

    public void setPrimerAcceso(boolean primerAcceso) {
        this.primerAcceso = primerAcceso;
    }

    public List<String> getRoles() {
        return roles;
    }

    public void setRoles(List<String> roles) {
        this.roles = roles;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}