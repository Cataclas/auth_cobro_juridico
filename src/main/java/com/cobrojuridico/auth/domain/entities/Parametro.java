package com.cobrojuridico.auth.domain.entities;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "parametros")
public class Parametro {

    @Id
    @Column(name = "id_parametro", length = 36)
    private String idParametro;

    @Column(name = "categoria", nullable = false, length = 50)
    private String categoria;

    @Column(name = "nombre_parametro", nullable = false, length = 100)
    private String nombreParametro;

    @Column(name = "valor_parametro", nullable = false, length = 500)
    private String valorParametro;

    @Column(name = "activo", length = 1)
    private Character activo = 'S';

    @Column(name = "fec_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "usuario_creacion", nullable = false, length = 50)
    private String usuarioCreacion;

    @Column(name = "fec_modificacion")
    private LocalDateTime fechaModificacion;

    @Column(name = "usuario_modificacion", length = 50)
    private String usuarioModificacion;

    // Constructores
    public Parametro() {}

    // Getters y Setters
    public String getIdParametro() { return idParametro; }
    public void setIdParametro(String idParametro) { this.idParametro = idParametro; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public String getNombreParametro() { return nombreParametro; }
    public void setNombreParametro(String nombreParametro) { this.nombreParametro = nombreParametro; }

    public String getValorParametro() { return valorParametro; }
    public void setValorParametro(String valorParametro) { this.valorParametro = valorParametro; }

    public Character getActivo() { return activo; }
    public void setActivo(Character activo) { this.activo = activo; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public String getUsuarioCreacion() { return usuarioCreacion; }
    public void setUsuarioCreacion(String usuarioCreacion) { this.usuarioCreacion = usuarioCreacion; }

    public LocalDateTime getFechaModificacion() { return fechaModificacion; }
    public void setFechaModificacion(LocalDateTime fechaModificacion) { this.fechaModificacion = fechaModificacion; }

    public String getUsuarioModificacion() { return usuarioModificacion; }
    public void setUsuarioModificacion(String usuarioModificacion) { this.usuarioModificacion = usuarioModificacion; }
}