package com.example.flota.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public class CombustibleRequest {

    @NotNull(message = "Selecciona un vehiculo")
    private Long vehiculoId;

    @NotNull(message = "Los litros son obligatorios")
    @DecimalMin(value = "0.01", message = "Los litros deben ser mayores que 0")
    private BigDecimal litros;

    @NotNull(message = "El costo es obligatorio")
    @DecimalMin(value = "0.01", message = "El costo debe ser mayor que 0")
    private BigDecimal costo;

    public Long getVehiculoId() { return vehiculoId; }
    public void setVehiculoId(Long vehiculoId) { this.vehiculoId = vehiculoId; }

    public BigDecimal getLitros() { return litros; }
    public void setLitros(BigDecimal litros) { this.litros = litros; }

    public BigDecimal getCosto() { return costo; }
    public void setCosto(BigDecimal costo) { this.costo = costo; }
}
