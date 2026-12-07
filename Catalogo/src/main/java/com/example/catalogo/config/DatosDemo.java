package com.example.catalogo.config;

import java.math.BigDecimal;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.example.catalogo.model.TipoServicio;
import com.example.catalogo.repository.TipoServicioRepository;

@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DatosDemo implements CommandLineRunner {

    private final TipoServicioRepository tipos;

    public DatosDemo(TipoServicioRepository tipos) {
        this.tipos = tipos;
    }

    @Override
    public void run(String... args) {
        if (tipos.count() > 0) {
            return;
        }
        guardar("SR001", "Transporte escolar", new BigDecimal("8000"), new BigDecimal("350"));
        guardar("SR002", "Transporte turistico", new BigDecimal("15000"), new BigDecimal("500"));
        guardar("SR003", "Transporte corporativo", new BigDecimal("20000"), new BigDecimal("600"));
        guardar("SR004", "Servicio especial", new BigDecimal("25000"), new BigDecimal("750"));
    }

    private void guardar(String codigo, String nombre, BigDecimal precioBase, BigDecimal precioPorKm) {
        TipoServicio t = new TipoServicio();
        t.setCodigo(codigo);
        t.setNombre(nombre);
        t.setPrecioBase(precioBase);
        t.setPrecioPorKm(precioPorKm);
        t.setActivo(true);
        tipos.save(t);
    }
}
