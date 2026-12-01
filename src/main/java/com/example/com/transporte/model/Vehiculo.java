package com.example.com.transporte.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "vehiculos")
@Data
@NoArgsConstructor
@AllArgsConstructor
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
    private String estado; // "DISPONIBLE", "EN_RUTA", "FUERA_DE_SERVICIO"
    private Integer kilometraje;
    private Integer proximoMantenimiento;

    public Vehiculo(Long id, String patente, String modelo, Integer capacidad, String estado) {
        this.id = id;
        this.patente = patente;
        this.modelo = modelo;
        this.capacidad = capacidad;
        this.estado = estado;
    }

    @Transient
    @com.fasterxml.jackson.annotation.JsonProperty(access = com.fasterxml.jackson.annotation.JsonProperty.Access.READ_ONLY)
    public String getAlertaMantenimiento() {
        if (kilometraje == null || proximoMantenimiento == null) return "SIN_DATOS";
        if (kilometraje >= proximoMantenimiento) return "VENCIDO";
        if (proximoMantenimiento - kilometraje <= 1000) return "PROXIMO";
        return "AL_DIA";
    }
}
