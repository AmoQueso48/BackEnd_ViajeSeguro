package com.example.com.transporte.controller;

import com.example.com.transporte.dto.NovedadRequest;
import com.example.com.transporte.model.Novedad;
import com.example.com.transporte.model.Viaje;
import com.example.com.transporte.repository.NovedadRepository;
import com.example.com.transporte.repository.ViajeRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/novedades")
@RequiredArgsConstructor
@Tag(name = "Novedades", description = "Reporte de incidencias por parte del conductor")
public class NovedadController {

    private final NovedadRepository novedadRepository;
    private final ViajeRepository viajeRepository;

    @GetMapping
    @Operation(summary = "Listar todas las novedades reportadas")
    public ResponseEntity<List<Novedad>> listarTodas() {
        return ResponseEntity.ok(novedadRepository.findAll());
    }

    @PostMapping
    @Operation(summary = "Reportar una novedad en un viaje (Conductor)")
    public ResponseEntity<Novedad> crear(@RequestBody NovedadRequest request, Authentication auth) {
        if (request.getViajeId() == null || request.getTipoNovedad() == null || request.getTipoNovedad().isBlank() || request.getDescripcion() == null || request.getDescripcion().isBlank() || request.getDescripcion().length() > 500)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Datos de novedad inválidos");
        Viaje viaje = viajeRepository.findById(request.getViajeId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Viaje no encontrado"));

        if (viaje.getConductor() == null || !viaje.getConductor().getEmail().equals(auth.getName())) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Viaje ajeno");
        if (!List.of("ASIGNADO", "EN_CURSO", "CON_RETRASO").contains(viaje.getEstado())) throw new ResponseStatusException(HttpStatus.CONFLICT, "Viaje no activo");
        Novedad novedad = new Novedad();
        novedad.setTipoNovedad(request.getTipoNovedad());
        novedad.setDescripcion(request.getDescripcion());
        novedad.setFechaReporte(LocalDateTime.now());
        novedad.setViaje(viaje);

        return ResponseEntity.status(HttpStatus.CREATED).body(novedadRepository.save(novedad));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar una novedad")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        novedadRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
