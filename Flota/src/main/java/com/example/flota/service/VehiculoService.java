package com.example.flota.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.flota.dto.VehiculoRequest;
import com.example.flota.model.Vehiculo;
import com.example.flota.repository.MantenimientoRepository;
import com.example.flota.repository.RegistroCombustibleRepository;
import com.example.flota.repository.VehiculoRepository;

@Service
@Transactional
public class VehiculoService {

    private final VehiculoRepository vehiculos;
    private final RegistroCombustibleRepository combustible;
    private final MantenimientoRepository mantenimientos;

    public VehiculoService(VehiculoRepository vehiculos, RegistroCombustibleRepository combustible,
                            MantenimientoRepository mantenimientos) {
        this.vehiculos = vehiculos;
        this.combustible = combustible;
        this.mantenimientos = mantenimientos;
    }

    public List<Vehiculo> listar() {
        return vehiculos.findAll();
    }

    public List<Vehiculo> disponibles() {
        return vehiculos.findByEstado("DISPONIBLE").stream()
                .filter(v -> !"VENCIDO".equals(v.getAlertaMantenimiento()))
                .toList();
    }

    public Vehiculo buscar(Long id) {
        return vehiculos.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vehiculo no encontrado"));
    }

    public Vehiculo crear(VehiculoRequest datos) {
        validarKilometraje(datos);
        Vehiculo v = new Vehiculo();
        aplicar(v, datos);
        return vehiculos.saveAndFlush(v);
    }

    public Vehiculo actualizar(Long id, VehiculoRequest datos) {
        validarKilometraje(datos);
        Vehiculo v = vehiculos.buscarParaActualizar(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vehiculo no encontrado"));
        if ("EN_RUTA".equals(v.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El vehiculo esta en ruta");
        }
        aplicar(v, datos);
        return vehiculos.saveAndFlush(v);
    }

    public void eliminar(Long id) {
        Vehiculo v = vehiculos.buscarParaActualizar(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vehiculo no encontrado"));
        if (combustible.existsByVehiculoId(id) || mantenimientos.existsByVehiculoId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El vehiculo tiene cargas o mantenciones registradas");
        }
        vehiculos.delete(v);
    }

    private void aplicar(Vehiculo v, VehiculoRequest datos) {
        v.setPatente(datos.getPatente().trim().toUpperCase());
        v.setModelo(datos.getModelo());
        v.setCapacidad(datos.getCapacidad());
        v.setEstado(datos.getEstado());
        v.setKilometraje(datos.getKilometraje());
        v.setProximoMantenimiento(datos.getProximoMantenimiento());
    }

    private void validarKilometraje(VehiculoRequest datos) {
        boolean kmPresente = datos.getKilometraje() != null;
        boolean proximoPresente = datos.getProximoMantenimiento() != null;
        if (kmPresente != proximoPresente) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ingresa ambos kilometrajes o ninguno");
        }
        if (kmPresente && datos.getProximoMantenimiento() <= datos.getKilometraje()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El proximo mantenimiento debe superar el kilometraje actual");
        }
    }
}
