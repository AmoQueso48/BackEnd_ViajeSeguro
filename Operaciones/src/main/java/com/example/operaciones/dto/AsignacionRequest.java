package com.example.operaciones.dto;

import jakarta.validation.constraints.NotNull;

public class AsignacionRequest {

    @NotNull(message = "Selecciona un vehiculo")
    private Long vehiculoId;

    @NotNull(message = "Selecciona un conductor")
    private Long conductorId;

    public Long getVehiculoId() { return vehiculoId; }
    public void setVehiculoId(Long vehiculoId) { this.vehiculoId = vehiculoId; }

    public Long getConductorId() { return conductorId; }
    public void setConductorId(Long conductorId) { this.conductorId = conductorId; }
}
