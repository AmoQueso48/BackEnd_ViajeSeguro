package com.example.operaciones.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ResolverNovedadRequest {

    @NotBlank(message = "Describe la resolucion")
    @Size(max = 500, message = "La resolucion no puede superar 500 caracteres")
    private String resolucion;

    public String getResolucion() { return resolucion; }
    public void setResolucion(String resolucion) { this.resolucion = resolucion; }
}
