package com.example.com.transporte.model;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "registros_combustible")
@Data
public class RegistroCombustible {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "vehiculo_id", nullable = false)
    private Vehiculo vehiculo;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal litros;
    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal costo;
    @Column(nullable = false)
    private LocalDateTime fecha;
}
