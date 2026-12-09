package com.example.operaciones.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

@Entity
@Table(name = "vehiculos")
public class Vehiculo {

    @Id
    private Long id;

    @Column(nullable = false)
    private String patente;

    @Column(nullable = false)
    private String modelo;

    @Column(nullable = false)
    private Integer capacidad;

    @Column(nullable = false)
    private String estado;

    private Integer kilometraje;

    private Integer proximoMantenimiento;

    public Long getId() { return id; }
    public String getPatente() { return patente; }
    public String getModelo() { return modelo; }
    public Integer getCapacidad() { return capacidad; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public Integer getKilometraje() { return kilometraje; }
    public Integer getProximoMantenimiento() { return proximoMantenimiento; }

    @Transient
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public String getAlertaMantenimiento() {
        if (kilometraje == null || proximoMantenimiento == null) return "SIN_DATOS";
        if (kilometraje >= proximoMantenimiento) return "VENCIDO";
        if (proximoMantenimiento - kilometraje <= 1000) return "PROXIMO";
        return "AL_DIA";
    }
}
