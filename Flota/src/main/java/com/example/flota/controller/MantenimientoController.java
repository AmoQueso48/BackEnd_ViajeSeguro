package com.example.flota.controller;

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

import com.example.flota.dto.MantenimientoRequest;
import com.example.flota.model.Mantenimiento;
import com.example.flota.service.MantenimientoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/interno/flota/mantenimiento")
@Tag(name = "Mantencion", description = "CRUD de mantenciones preventivas y correctivas")
public class MantenimientoController {

    private final MantenimientoService servicio;

    public MantenimientoController(MantenimientoService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @Operation(summary = "Listar mantenciones")
    public List<Mantenimiento> listar() {
        return servicio.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Ver el detalle de una mantencion")
    public Mantenimiento detalle(@PathVariable Long id) {
        return servicio.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Programar una mantencion")
    public Mantenimiento crear(@Valid @RequestBody MantenimientoRequest datos) {
        return servicio.crear(datos);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar o avanzar el estado de una mantencion")
    public Mantenimiento editar(@PathVariable Long id, @Valid @RequestBody MantenimientoRequest datos) {
        return servicio.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar una mantencion programada")
    public void eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
    }
}
