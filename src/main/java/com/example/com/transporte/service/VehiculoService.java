package com.example.com.transporte.service;

import com.example.com.transporte.model.Vehiculo;
import com.example.com.transporte.repository.VehiculoRepository;
import com.example.com.transporte.repository.ViajeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class VehiculoService {
    private final VehiculoRepository vehiculos;
    private final ViajeRepository viajes;
    private final com.example.com.transporte.repository.RegistroCombustibleRepository combustible;
    public List<Vehiculo> listar() { return vehiculos.findAll(); }
    public List<Vehiculo> disponibles() { return vehiculos.findByEstado("DISPONIBLE").stream().filter(v -> !"VENCIDO".equals(v.getAlertaMantenimiento())).toList(); }
    public Vehiculo buscar(Long id) { return vehiculos.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vehículo no encontrado")); }
    private void validar(Vehiculo v) {
        if (v.getPatente() == null || v.getPatente().isBlank() || v.getModelo() == null || v.getModelo().isBlank() || v.getCapacidad() == null || v.getCapacidad() < 1 || v.getCapacidad() > 60 || v.getEstado() == null || !List.of("DISPONIBLE", "FUERA_DE_SERVICIO").contains(v.getEstado()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Datos del vehículo inválidos");
        if ((v.getKilometraje() == null) != (v.getProximoMantenimiento() == null)
                || (v.getKilometraje() != null && (v.getKilometraje() < 0 || v.getProximoMantenimiento() <= 0)))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ingresa ambos kilometrajes válidos");
    }
    public Vehiculo crear(Vehiculo v) { validar(v); v.setId(null); return vehiculos.saveAndFlush(v); }
    public Vehiculo actualizar(Long id, Vehiculo datos) {
        validar(datos);
        Vehiculo v = vehiculos.buscarParaActualizar(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if ("EN_RUTA".equals(v.getEstado())) throw new ResponseStatusException(HttpStatus.CONFLICT, "Vehículo en ruta");
        v.setPatente(datos.getPatente()); v.setModelo(datos.getModelo()); v.setCapacidad(datos.getCapacidad()); v.setEstado(datos.getEstado());
        v.setKilometraje(datos.getKilometraje()); v.setProximoMantenimiento(datos.getProximoMantenimiento());
        return vehiculos.saveAndFlush(v);
    }
    public void eliminar(Long id) {
        Vehiculo v = vehiculos.buscarParaActualizar(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (viajes.existsByVehiculoId(id) || combustible.existsByVehiculoId(id)) throw new ResponseStatusException(HttpStatus.CONFLICT, "Vehículo con viajes o cargas asociadas");
        vehiculos.delete(v);
    }
}
