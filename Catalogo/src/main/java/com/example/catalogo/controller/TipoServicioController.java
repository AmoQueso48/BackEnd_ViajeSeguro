package com.example.catalogo.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.catalogo.dto.TipoServicioRequest;
import com.example.catalogo.model.TipoServicio;
import com.example.catalogo.service.TipoServicioService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/interno/catalogo/tipos-servicio")
@Tag(name = "Tipos de servicio", description = "Catalogo de servicios y tarifas (precio base + precio por km)")
public class TipoServicioController {

    private final TipoServicioService servicio;

    public TipoServicioController(TipoServicioService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @Operation(summary = "Listar el catalogo de tipos de servicio")
    public List<TipoServicio> listar() {
        return servicio.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Ver el detalle de un tipo de servicio")
    public TipoServicio detalle(@PathVariable Long id) {
        return servicio.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear un tipo de servicio")
    public TipoServicio crear(@Valid @RequestBody TipoServicioRequest datos) {
        return servicio.crear(datos);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar un tipo de servicio")
    public TipoServicio editar(@PathVariable Long id, @Valid @RequestBody TipoServicioRequest datos) {
        return servicio.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar un tipo de servicio")
    public void eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
    }
}
