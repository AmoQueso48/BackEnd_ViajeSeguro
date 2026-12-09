package com.example.flota.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.flota.dto.CombustibleRequest;
import com.example.flota.model.RegistroCombustible;
import com.example.flota.model.Vehiculo;
import com.example.flota.repository.RegistroCombustibleRepository;
import com.example.flota.repository.VehiculoRepository;

@Service
@Transactional
public class CombustibleService {

    private final RegistroCombustibleRepository registros;
    private final VehiculoRepository vehiculos;

    public CombustibleService(RegistroCombustibleRepository registros, VehiculoRepository vehiculos) {
        this.registros = registros;
        this.vehiculos = vehiculos;
    }

    public List<RegistroCombustible> listar() {
        return registros.findAllByOrderByFechaDesc();
    }

    public RegistroCombustible buscar(Long id) {
        return registros.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Registro no encontrado"));
    }

    public RegistroCombustible crear(CombustibleRequest datos) {
        RegistroCombustible r = new RegistroCombustible();
        r.setVehiculo(buscarVehiculo(datos.getVehiculoId()));
        r.setLitros(datos.getLitros());
        r.setCosto(datos.getCosto());
        r.setFecha(LocalDateTime.now());
        return registros.save(r);
    }

    public RegistroCombustible actualizar(Long id, CombustibleRequest datos) {
        RegistroCombustible r = registros.buscarParaActualizar(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Registro no encontrado"));
        r.setVehiculo(buscarVehiculo(datos.getVehiculoId()));
        r.setLitros(datos.getLitros());
        r.setCosto(datos.getCosto());
        return registros.save(r);
    }

    public void eliminar(Long id) {
        RegistroCombustible r = registros.buscarParaActualizar(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Registro no encontrado"));
        registros.delete(r);
    }

    private Vehiculo buscarVehiculo(Long id) {
        return vehiculos.buscarParaActualizar(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vehiculo no encontrado"));
    }
}
