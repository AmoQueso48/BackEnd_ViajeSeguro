package com.example.operaciones.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.operaciones.dto.NovedadRequest;
import com.example.operaciones.dto.ResolverNovedadRequest;
import com.example.operaciones.model.Novedad;
import com.example.operaciones.service.NovedadService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/interno/operaciones/novedades")
@Tag(name = "Novedades", description = "Reporte y resolucion de incidencias durante un viaje")
public class NovedadController {

    private final NovedadService servicio;

    public NovedadController(NovedadService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @Operation(summary = "Listar todas las novedades")
    public List<Novedad> listar() {
        return servicio.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Ver el detalle de una novedad")
    public Novedad detalle(@PathVariable Long id) {
        return servicio.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Reportar una novedad en un viaje activo")
    public Novedad crear(@Valid @RequestBody NovedadRequest datos, Authentication authentication) {
        return servicio.crear(datos, authentication.getName());
    }

    @PutMapping("/{id}/resolver")
    @Operation(summary = "Marcar una novedad como resuelta")
    public Novedad resolver(@PathVariable Long id, @Valid @RequestBody ResolverNovedadRequest datos) {
        return servicio.resolver(id, datos);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar una novedad")
    public void eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
    }
}
