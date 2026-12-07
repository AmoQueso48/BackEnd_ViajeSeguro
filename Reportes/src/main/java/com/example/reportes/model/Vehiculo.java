package com.example.reportes.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "vehiculos")
public class Vehiculo {

    @Id
    private Long id;

    @Column(nullable = false)
    private String estado;

    public Long getId() { return id; }
    public String getEstado() { return estado; }
}
