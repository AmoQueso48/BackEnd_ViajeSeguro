package com.example.flota.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.example.flota.model.Vehiculo;
import com.example.flota.repository.VehiculoRepository;

@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DatosDemo implements CommandLineRunner {

    private final VehiculoRepository vehiculos;

    public DatosDemo(VehiculoRepository vehiculos) {
        this.vehiculos = vehiculos;
    }

    @Override
    public void run(String... args) {
        if (vehiculos.count() > 0) {
            return;
        }
        guardar("AB1234", "Mercedes BUS 400", 50, "EN_RUTA", 145000, 150000);
        guardar("CD5678", "Volvo Paradiso 1800", 45, "DISPONIBLE", 95000, 100000);
        guardar("EF9012", "Scania Marcopolo", 40, "FUERA_DE_SERVICIO", 210000, 210500);
    }

    private void guardar(String patente, String modelo, int capacidad, String estado, int km, int proximo) {
        Vehiculo v = new Vehiculo(null, patente, modelo, capacidad, estado);
        v.setKilometraje(km);
        v.setProximoMantenimiento(proximo);
        vehiculos.save(v);
    }
}
