package com.example.reportes.service;

import org.springframework.stereotype.Service;

import com.example.reportes.dto.IndicadoresResponse;
import com.example.reportes.repository.MantenimientoRepository;
import com.example.reportes.repository.NovedadRepository;
import com.example.reportes.repository.RegistroCombustibleRepository;
import com.example.reportes.repository.VehiculoRepository;
import com.example.reportes.repository.ViajeRepository;

@Service
public class ReporteService {

    private final VehiculoRepository vehiculos;
    private final ViajeRepository viajes;
    private final RegistroCombustibleRepository combustible;
    private final MantenimientoRepository mantenimientos;
    private final NovedadRepository novedades;

    public ReporteService(VehiculoRepository vehiculos, ViajeRepository viajes,
                           RegistroCombustibleRepository combustible,
                           MantenimientoRepository mantenimientos,
                           NovedadRepository novedades) {
        this.vehiculos = vehiculos;
        this.viajes = viajes;
        this.combustible = combustible;
        this.mantenimientos = mantenimientos;
        this.novedades = novedades;
    }

    public IndicadoresResponse calcular() {
        IndicadoresResponse r = new IndicadoresResponse();

        long totalVehiculos = vehiculos.count();
        long enRuta = vehiculos.countByEstado("EN_RUTA");
        long disponibles = vehiculos.countByEstado("DISPONIBLE");
        long fueraServicio = vehiculos.countByEstado("FUERA_DE_SERVICIO");
        r.setTotalVehiculos(totalVehiculos);
        r.setVehiculosEnRuta(enRuta);
        r.setVehiculosDisponibles(disponibles);
        r.setVehiculosFueraServicio(fueraServicio);
        r.setUtilizacionFlotaPct(totalVehiculos == 0 ? 0 : (int) Math.round((enRuta * 100.0) / totalVehiculos));

        r.setTotalViajes(viajes.count());
        r.setViajesPendientes(viajes.countByEstado("PENDIENTE"));
        r.setViajesAsignados(viajes.countByEstado("ASIGNADO"));
        r.setViajesEnCurso(viajes.countByEstado("EN_CURSO"));
        r.setViajesConRetraso(viajes.countByEstado("CON_RETRASO"));
        r.setViajesFinalizados(viajes.countByEstado("FINALIZADO"));
        r.setViajesCancelados(viajes.countByEstado("CANCELADO"));
        r.setPasajerosTransportados(viajes.sumarPasajerosPorEstado("FINALIZADO"));
        r.setCalificacionPromedio(viajes.promedioCalificacion());

        r.setNovedadesAbiertas(novedades.countByEstado("ABIERTA"));
        r.setNovedadesResueltas(novedades.countByEstado("RESUELTA"));

        r.setCostoCombustibleTotal(combustible.sumarCosto());
        r.setLitrosCombustibleTotal(combustible.sumarLitros());

        r.setCostoMantenimientoTotal(mantenimientos.sumarCosto());
        r.setMantencionesProgramadas(mantenimientos.countByEstado("PROGRAMADO"));
        r.setMantencionesEnTaller(mantenimientos.countByEstado("EN_TALLER"));
        r.setMantencionesRealizadas(mantenimientos.countByEstado("REALIZADO"));

        return r;
    }
}
