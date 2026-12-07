package com.example.reportes.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "viajes")
public class Viaje {

    @Id
    private Long id;

    @Column(nullable = false)
    private String estado;

    @Column(nullable = false)
    private Integer cantidadPasajeros;

    private Integer calificacion;

    public Long getId() { return id; }
    public String getEstado() { return estado; }
    public Integer getCantidadPasajeros() { return cantidadPasajeros; }
    public Integer getCalificacion() { return calificacion; }
}
