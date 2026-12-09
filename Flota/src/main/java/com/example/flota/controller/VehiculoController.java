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

import com.example.flota.dto.VehiculoRequest;
import com.example.flota.model.Vehiculo;
import com.example.flota.service.VehiculoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/interno/flota/vehiculos")
@Tag(name = "Vehiculos", description = "CRUD de la flota de buses")
public class VehiculoController {

    private final VehiculoService servicio;

    public VehiculoController(VehiculoService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @Operation(summary = "Listar todos los vehiculos")
    public List<Vehiculo> listar() {
        return servicio.listar();
    }

    @GetMapping("/disponibles")
    @Operation(summary = "Listar vehiculos disponibles y al dia con su mantencion")
    public List<Vehiculo> disponibles() {
        return servicio.disponibles();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Ver el detalle de un vehiculo")
    public Vehiculo detalle(@PathVariable Long id) {
        return servicio.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear un vehiculo")
    public Vehiculo crear(@Valid @RequestBody VehiculoRequest datos) {
        return servicio.crear(datos);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar un vehiculo")
    public Vehiculo editar(@PathVariable Long id, @Valid @RequestBody VehiculoRequest datos) {
        return servicio.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar un vehiculo")
    public void eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
    }
}
