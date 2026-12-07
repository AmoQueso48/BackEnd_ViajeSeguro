package com.example.reportes.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "registros_combustible")
public class RegistroCombustible {

    @Id
    private Long id;

    @Column(nullable = false)
    private BigDecimal litros;

    @Column(nullable = false)
    private BigDecimal costo;

    public Long getId() { return id; }
    public BigDecimal getLitros() { return litros; }
    public BigDecimal getCosto() { return costo; }
}
