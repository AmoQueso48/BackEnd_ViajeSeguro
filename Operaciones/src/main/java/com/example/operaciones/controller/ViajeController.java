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

import com.example.operaciones.dto.AsignacionRequest;
import com.example.operaciones.dto.CalificacionRequest;
import com.example.operaciones.dto.EstadoRequest;
import com.example.operaciones.dto.ViajeRequest;
import com.example.operaciones.model.Viaje;
import com.example.operaciones.service.ViajeService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/interno/operaciones/viajes")
@Tag(name = "Viajes", description = "Solicitud, asignacion, estado, calificacion y cancelacion de viajes")
public class ViajeController {

    private final ViajeService servicio;

    public ViajeController(ViajeService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @Operation(summary = "Listar todos los viajes")
    public List<Viaje> listarTodos() {
        return servicio.listarTodos();
    }

    @GetMapping("/pendientes")
    @Operation(summary = "Listar viajes pendientes de asignacion")
    public List<Viaje> listarPendientes() {
        return servicio.listarPendientes();
    }

    @GetMapping("/mis-viajes")
    @Operation(summary = "Listar los viajes del cliente o conductor autenticado")
    public List<Viaje> listarMisViajes(Authentication authentication) {
        return servicio.listarPorUsuarioAutenticado(authentication.getName());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Ver el detalle de un viaje")
    public Viaje detalle(@PathVariable Long id) {
        return servicio.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Solicitar un nuevo viaje")
    public Viaje crear(@Valid @RequestBody ViajeRequest datos, Authentication authentication) {
        return servicio.crearViaje(datos, authentication.getName());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar una solicitud pendiente")
    public Viaje editar(@PathVariable Long id, @Valid @RequestBody ViajeRequest datos) {
        return servicio.editarSolicitud(id, datos);
    }

    @PutMapping("/{id}/asignar")
    @Operation(summary = "Asignar vehiculo y conductor a un viaje")
    public Viaje asignar(@PathVariable Long id, @Valid @RequestBody AsignacionRequest datos) {
        return servicio.asignarVehiculoYConductor(id, datos);
    }

    @PutMapping("/{id}/estado")
    @Operation(summary = "Actualizar el estado del viaje")
    public Viaje actualizarEstado(@PathVariable Long id, @Valid @RequestBody EstadoRequest datos, Authentication authentication) {
        return servicio.actualizarEstado(id, datos.getEstado(), authentication.getName());
    }

    @PutMapping("/{id}/calificar")
    @Operation(summary = "Calificar un viaje finalizado")
    public Viaje calificar(@PathVariable Long id, @Valid @RequestBody CalificacionRequest datos, Authentication authentication) {
        return servicio.calificarViaje(id, datos.getCalificacion(), authentication.getName());
    }

    @PutMapping("/{id}/cancelar")
    @Operation(summary = "Cancelar una solicitud pendiente o revertir una asignacion")
    public Viaje cancelar(@PathVariable Long id, Authentication authentication) {
        return servicio.cancelarViaje(id, authentication.getName());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar una solicitud pendiente")
    public void eliminar(@PathVariable Long id) {
        servicio.eliminarViaje(id);
    }
}
