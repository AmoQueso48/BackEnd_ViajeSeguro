package com.example.com.transporte.controller;

import com.example.com.transporte.dto.CombustibleRequest;
import com.example.com.transporte.model.RegistroCombustible;
import com.example.com.transporte.service.CombustibleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/vehiculos/combustible")
@RequiredArgsConstructor
@Tag(name = "Combustible", description = "Registro de cargas de combustible (Admin)")
public class CombustibleController {
    private final CombustibleService servicio;
    @GetMapping
    @Operation(summary = "Listar cargas de combustible")
    public List<RegistroCombustible> listar() { return servicio.listar(); }
    @PostMapping
    @Operation(summary = "Registrar litros y costo de una carga")
    public ResponseEntity<RegistroCombustible> crear(@RequestBody CombustibleRequest datos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.crear(datos));
    }
}
