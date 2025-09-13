package com.cobrojuridico.auth.domain.entities;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "otp_sessions")
public class OtpSession {

    @Id
    @Column(name = "correo_electronico")
    private String correoElectronico;

    @Column(name = "token")
    private String token;

    @Column(name = "fecha_creacion")
    private LocalDateTime fechaCreacion;

    public OtpSession() {}

    public OtpSession(String correoElectronico, String token) {
        this.correoElectronico = correoElectronico;
        this.token = token;
        this.fechaCreacion = LocalDateTime.now();
    }

    public String getCorreoElectronico() { return correoElectronico; }
    public void setCorreoElectronico(String correoElectronico) { this.correoElectronico = correoElectronico; }
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
}