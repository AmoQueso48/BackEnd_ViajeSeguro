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

import com.example.flota.dto.CombustibleRequest;
import com.example.flota.model.RegistroCombustible;
import com.example.flota.service.CombustibleService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/interno/flota/combustible")
@Tag(name = "Combustible", description = "CRUD de cargas de combustible por vehiculo")
public class CombustibleController {

    private final CombustibleService servicio;

    public CombustibleController(CombustibleService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @Operation(summary = "Listar cargas de combustible")
    public List<RegistroCombustible> listar() {
        return servicio.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Ver el detalle de una carga")
    public RegistroCombustible detalle(@PathVariable Long id) {
        return servicio.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar una carga de combustible")
    public RegistroCombustible crear(@Valid @RequestBody CombustibleRequest datos) {
        return servicio.crear(datos);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Corregir una carga de combustible")
    public RegistroCombustible editar(@PathVariable Long id, @Valid @RequestBody CombustibleRequest datos) {
        return servicio.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar una carga de combustible")
    public void eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
    }
}
