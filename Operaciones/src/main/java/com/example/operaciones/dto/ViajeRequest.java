package com.example.operaciones.dto;

import java.time.LocalDateTime;
import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public class ViajeRequest {

    @NotBlank(message = "El origen es obligatorio")
    private String origen;

    @NotBlank(message = "El destino es obligatorio")
    private String destino;

    @NotNull(message = "La cantidad de pasajeros es obligatoria")
    @Min(value = 1, message = "Debe haber al menos 1 pasajero")
    @Max(value = 50, message = "No puede superar 50 pasajeros")
    private Integer cantidadPasajeros;

    @NotBlank(message = "El tipo de servicio es obligatorio")
    @Pattern(regexp = "SR[0-9]{3}", message = "Tipo de servicio invalido")
    private String tipoServicio;

    @NotNull(message = "La fecha y hora son obligatorias")
    private LocalDateTime fechaHora;

    @NotNull(message = "Los kilometros estimados son obligatorios")
    @DecimalMin(value = "0.1", message = "La distancia minima es 0.1 km")
    @Digits(integer = 7, fraction = 1)
    private BigDecimal kmEstimados;

    public BigDecimal getKmEstimados() { return kmEstimados; }
    public void setKmEstimados(BigDecimal kmEstimados) { this.kmEstimados = kmEstimados; }

    public String getOrigen() { return origen; }
    public void setOrigen(String origen) { this.origen = origen; }

    public String getDestino() { return destino; }
    public void setDestino(String destino) { this.destino = destino; }

    public Integer getCantidadPasajeros() { return cantidadPasajeros; }
    public void setCantidadPasajeros(Integer cantidadPasajeros) { this.cantidadPasajeros = cantidadPasajeros; }

    public String getTipoServicio() { return tipoServicio; }
    public void setTipoServicio(String tipoServicio) { this.tipoServicio = tipoServicio; }

    public LocalDateTime getFechaHora() { return fechaHora; }
    public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }
}
