package com.example.flota.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

import com.fasterxml.jackson.annotation.JsonProperty;

@Entity
@Table(name = "vehiculos")
public class Vehiculo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String patente;

    @Column(nullable = false)
    private String modelo;

    @Column(nullable = false)
    private Integer capacidad;

    @Column(nullable = false)
    private String estado;

    private Integer kilometraje;

    private Integer proximoMantenimiento;

    public Vehiculo() {
    }

    public Vehiculo(Long id, String patente, String modelo, Integer capacidad, String estado) {
        this.id = id;
        this.patente = patente;
        this.modelo = modelo;
        this.capacidad = capacidad;
        this.estado = estado;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getPatente() { return patente; }
    public void setPatente(String patente) { this.patente = patente; }

    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }

    public Integer getCapacidad() { return capacidad; }
    public void setCapacidad(Integer capacidad) { this.capacidad = capacidad; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public Integer getKilometraje() { return kilometraje; }
    public void setKilometraje(Integer kilometraje) { this.kilometraje = kilometraje; }

    public Integer getProximoMantenimiento() { return proximoMantenimiento; }
    public void setProximoMantenimiento(Integer proximoMantenimiento) { this.proximoMantenimiento = proximoMantenimiento; }

    @Transient
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public String getAlertaMantenimiento() {
        if (kilometraje == null || proximoMantenimiento == null) return "SIN_DATOS";
        if (kilometraje >= proximoMantenimiento) return "VENCIDO";
        if (proximoMantenimiento - kilometraje <= 1000) return "PROXIMO";
        return "AL_DIA";
    }
}
