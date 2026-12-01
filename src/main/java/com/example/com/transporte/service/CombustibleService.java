package com.example.com.transporte.service;

import com.example.com.transporte.dto.CombustibleRequest;
import com.example.com.transporte.model.RegistroCombustible;
import com.example.com.transporte.repository.RegistroCombustibleRepository;
import com.example.com.transporte.repository.VehiculoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CombustibleService {
    private final RegistroCombustibleRepository registros;
    private final VehiculoRepository vehiculos;
    public List<RegistroCombustible> listar() { return registros.findAll(); }
    public RegistroCombustible crear(CombustibleRequest datos) {
        if (datos.getVehiculoId() == null || !valido(datos.getLitros(), 1000000) || !valido(datos.getCosto(), 1000000000))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Litros y costo deben ser positivos, con hasta dos decimales");
        RegistroCombustible r = new RegistroCombustible();
        r.setVehiculo(vehiculos.buscarParaActualizar(datos.getVehiculoId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vehículo no encontrado")));
        r.setLitros(datos.getLitros());
        r.setCosto(datos.getCosto());
        r.setFecha(LocalDateTime.now());
        return registros.save(r);
    }
    private boolean valido(BigDecimal n, long max) {
        return n != null && n.signum() > 0 && n.compareTo(BigDecimal.valueOf(max)) <= 0 && n.stripTrailingZeros().scale() <= 2;
    }
}
