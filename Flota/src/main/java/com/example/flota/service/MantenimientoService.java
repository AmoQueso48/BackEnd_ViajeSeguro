package com.example.flota.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.flota.dto.MantenimientoRequest;
import com.example.flota.model.Mantenimiento;
import com.example.flota.model.Vehiculo;
import com.example.flota.repository.MantenimientoRepository;
import com.example.flota.repository.VehiculoRepository;

@Service
@Transactional
public class MantenimientoService {

    private final MantenimientoRepository mantenimientos;
    private final VehiculoRepository vehiculos;

    public MantenimientoService(MantenimientoRepository mantenimientos, VehiculoRepository vehiculos) {
        this.mantenimientos = mantenimientos;
        this.vehiculos = vehiculos;
    }

    public List<Mantenimiento> listar() {
        return mantenimientos.findAll();
    }

    public Mantenimiento buscar(Long id) {
        return mantenimientos.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mantencion no encontrada"));
    }

    public Mantenimiento crear(MantenimientoRequest datos) {
        validarRango(datos);
        Mantenimiento m = new Mantenimiento();
        m.setVehiculo(buscarVehiculo(datos.getVehiculoId()));
        aplicar(m, datos);
        Mantenimiento guardada = mantenimientos.save(m);
        if ("EN_TALLER".equals(datos.getEstado())) {
            marcarVehiculoEnTaller(guardada.getVehiculo());
        }
        return guardada;
    }

    public Mantenimiento actualizar(Long id, MantenimientoRequest datos) {
        validarRango(datos);
        Mantenimiento m = mantenimientos.buscarParaActualizar(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mantencion no encontrada"));
        if ("REALIZADO".equals(m.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Una mantencion realizada no se puede editar");
        }
        m.setVehiculo(buscarVehiculo(datos.getVehiculoId()));
        aplicar(m, datos);
        Mantenimiento guardada = mantenimientos.save(m);
        actualizarEstadoVehiculo(guardada);
        return guardada;
    }

    public void eliminar(Long id) {
        Mantenimiento m = mantenimientos.buscarParaActualizar(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mantencion no encontrada"));
        if (!"PROGRAMADO".equals(m.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Solo se puede eliminar una mantencion programada");
        }
        mantenimientos.delete(m);
    }

    private void aplicar(Mantenimiento m, MantenimientoRequest datos) {
        m.setFecha(datos.getFecha());
        m.setDescripcion(datos.getDescripcion());
        m.setTipo(datos.getTipo());
        m.setEstado(datos.getEstado());
        m.setKilometraje(datos.getKilometraje());
        m.setProximoMantenimiento(datos.getProximoMantenimiento());
        m.setCosto(datos.getCosto());
    }

    private void actualizarEstadoVehiculo(Mantenimiento m) {
        Vehiculo v = m.getVehiculo();
        if ("EN_TALLER".equals(m.getEstado())) {
            marcarVehiculoEnTaller(v);
        } else if ("REALIZADO".equals(m.getEstado())) {
            v.setEstado("DISPONIBLE");
            if (m.getKilometraje() != null) v.setKilometraje(m.getKilometraje());
            if (m.getProximoMantenimiento() != null) v.setProximoMantenimiento(m.getProximoMantenimiento());
            vehiculos.save(v);
        }
    }

    private void marcarVehiculoEnTaller(Vehiculo v) {
        v.setEstado("FUERA_DE_SERVICIO");
        vehiculos.save(v);
    }

    private void validarRango(MantenimientoRequest datos) {
        if (datos.getKilometraje() != null && datos.getProximoMantenimiento() != null
                && datos.getProximoMantenimiento() <= datos.getKilometraje()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El proximo mantenimiento debe superar el kilometraje actual");
        }
    }

    private Vehiculo buscarVehiculo(Long id) {
        return vehiculos.buscarParaActualizar(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vehiculo no encontrado"));
    }
}
