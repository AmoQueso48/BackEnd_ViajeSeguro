package com.example.operaciones.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class NovedadRequest {

    @NotNull(message = "Selecciona un viaje")
    private Long viajeId;

    @NotBlank(message = "El tipo de novedad es obligatorio")
    private String tipoNovedad;

    @NotBlank(message = "La descripcion es obligatoria")
    @Size(max = 500, message = "La descripcion no puede superar 500 caracteres")
    private String descripcion;

    public Long getViajeId() { return viajeId; }
    public void setViajeId(Long viajeId) { this.viajeId = viajeId; }

    public String getTipoNovedad() { return tipoNovedad; }
    public void setTipoNovedad(String tipoNovedad) { this.tipoNovedad = tipoNovedad; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
}
