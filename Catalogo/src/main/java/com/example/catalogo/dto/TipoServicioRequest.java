package com.example.catalogo.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class TipoServicioRequest {

    @NotBlank(message = "El codigo es obligatorio")
    @Pattern(regexp = "SR[0-9]{3}", message = "El codigo debe tener el formato SR seguido de 3 numeros")
    private String codigo;

    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

    @Size(max = 500, message = "La descripcion no puede superar 500 caracteres")
    private String descripcion;

    @NotNull(message = "El precio base es obligatorio")
    @DecimalMin(value = "0", message = "El precio base no puede ser negativo")
    private BigDecimal precioBase;

    @NotNull(message = "El precio por kilometro es obligatorio")
    @DecimalMin(value = "0", message = "El precio por kilometro no puede ser negativo")
    private BigDecimal precioPorKm;

    @NotNull(message = "Indica si el tipo de servicio esta activo")
    private Boolean activo;

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public BigDecimal getPrecioBase() { return precioBase; }
    public void setPrecioBase(BigDecimal precioBase) { this.precioBase = precioBase; }

    public BigDecimal getPrecioPorKm() { return precioPorKm; }
    public void setPrecioPorKm(BigDecimal precioPorKm) { this.precioPorKm = precioPorKm; }

    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }
}
