package com.example.operaciones.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.operaciones.dto.NovedadRequest;
import com.example.operaciones.dto.ResolverNovedadRequest;
import com.example.operaciones.model.Novedad;
import com.example.operaciones.model.Viaje;
import com.example.operaciones.repository.NovedadRepository;
import com.example.operaciones.repository.ViajeRepository;

@Service
@Transactional
public class NovedadService {

    private static final List<String> ESTADOS_VIAJE_ACTIVO = List.of("ASIGNADO", "EN_CURSO", "CON_RETRASO");

    private final NovedadRepository novedades;
    private final ViajeRepository viajes;

    public NovedadService(NovedadRepository novedades, ViajeRepository viajes) {
        this.novedades = novedades;
        this.viajes = viajes;
    }

    public List<Novedad> listar() {
        return novedades.findAll();
    }

    public Novedad buscar(Long id) {
        return novedades.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Novedad no encontrada"));
    }

    public Novedad crear(NovedadRequest datos, String emailConductor) {
        Viaje viaje = viajes.findById(datos.getViajeId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Viaje no encontrado"));
        if (viaje.getConductor() == null || !viaje.getConductor().getEmail().equals(emailConductor)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Viaje ajeno");
        }
        if (!ESTADOS_VIAJE_ACTIVO.contains(viaje.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El viaje no esta activo");
        }
        Novedad novedad = new Novedad();
        novedad.setTipoNovedad(datos.getTipoNovedad());
        novedad.setDescripcion(datos.getDescripcion());
        novedad.setFechaReporte(LocalDateTime.now());
        novedad.setEstado("ABIERTA");
        novedad.setViaje(viaje);
        return novedades.save(novedad);
    }

    public Novedad resolver(Long id, ResolverNovedadRequest datos) {
        Novedad novedad = novedades.buscarParaActualizar(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Novedad no encontrada"));
        if ("RESUELTA".equals(novedad.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La novedad ya esta resuelta");
        }
        novedad.setEstado("RESUELTA");
        novedad.setResolucion(datos.getResolucion());
        return novedades.save(novedad);
    }

    public void eliminar(Long id) {
        Novedad novedad = novedades.buscarParaActualizar(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Novedad no encontrada"));
        novedades.delete(novedad);
    }
}
