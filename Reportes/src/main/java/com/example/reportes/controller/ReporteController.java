package com.example.reportes.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.reportes.dto.IndicadoresResponse;
import com.example.reportes.service.ReporteService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/interno/reportes")
@Tag(name = "Reportes", description = "Indicadores operativos de la flota y los viajes")
public class ReporteController {

    private final ReporteService servicio;

    public ReporteController(ReporteService servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/indicadores")
    @Operation(summary = "Obtener el panel de indicadores operativos")
    public IndicadoresResponse indicadores() {
        return servicio.calcular();
    }
}
