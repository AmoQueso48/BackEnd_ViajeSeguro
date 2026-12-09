package com.example.reportes.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "mantenimientos")
public class Mantenimiento {

    @Id
    private Long id;

    @Column(nullable = false)
    private String estado;

    private BigDecimal costo;

    public Long getId() { return id; }
    public String getEstado() { return estado; }
    public BigDecimal getCosto() { return costo; }
}
