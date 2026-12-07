package com.example.flota.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class MantenimientoRequest {

    @NotNull(message = "Selecciona un vehiculo")
    private Long vehiculoId;

    @NotNull(message = "La fecha es obligatoria")
    private LocalDate fecha;

    @NotBlank(message = "Describe el trabajo a realizar")
    @Size(max = 500, message = "La descripcion no puede superar 500 caracteres")
    private String descripcion;

    @NotBlank(message = "El tipo es obligatorio")
    @Pattern(regexp = "PREVENTIVO|CORRECTIVO", message = "Tipo invalido")
    private String tipo;

    @NotBlank(message = "El estado es obligatorio")
    @Pattern(regexp = "PROGRAMADO|EN_TALLER|REALIZADO", message = "Estado invalido")
    private String estado;

    @Min(value = 0, message = "El kilometraje no puede ser negativo")
    private Integer kilometraje;

    @Min(value = 1, message = "El proximo mantenimiento debe ser mayor que 0")
    private Integer proximoMantenimiento;

    @DecimalMin(value = "0", message = "El costo no puede ser negativo")
    private BigDecimal costo;

    public Long getVehiculoId() { return vehiculoId; }
    public void setVehiculoId(Long vehiculoId) { this.vehiculoId = vehiculoId; }

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public Integer getKilometraje() { return kilometraje; }
    public void setKilometraje(Integer kilometraje) { this.kilometraje = kilometraje; }

    public Integer getProximoMantenimiento() { return proximoMantenimiento; }
    public void setProximoMantenimiento(Integer proximoMantenimiento) { this.proximoMantenimiento = proximoMantenimiento; }

    public BigDecimal getCosto() { return costo; }
    public void setCosto(BigDecimal costo) { this.costo = costo; }
}
