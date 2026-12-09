package com.example.reportes.dto;

import java.math.BigDecimal;

public class IndicadoresResponse {

    private long totalVehiculos;
    private long vehiculosEnRuta;
    private long vehiculosDisponibles;
    private long vehiculosFueraServicio;
    private int utilizacionFlotaPct;

    private long totalViajes;
    private long viajesPendientes;
    private long viajesAsignados;
    private long viajesEnCurso;
    private long viajesConRetraso;
    private long viajesFinalizados;
    private long viajesCancelados;
    private long pasajerosTransportados;
    private Double calificacionPromedio;

    private long novedadesAbiertas;
    private long novedadesResueltas;

    private BigDecimal costoCombustibleTotal;
    private BigDecimal litrosCombustibleTotal;
    private BigDecimal costoMantenimientoTotal;
    private long mantencionesProgramadas;
    private long mantencionesEnTaller;
    private long mantencionesRealizadas;

    public long getTotalVehiculos() { return totalVehiculos; }
    public void setTotalVehiculos(long totalVehiculos) { this.totalVehiculos = totalVehiculos; }

    public long getVehiculosEnRuta() { return vehiculosEnRuta; }
    public void setVehiculosEnRuta(long vehiculosEnRuta) { this.vehiculosEnRuta = vehiculosEnRuta; }

    public long getVehiculosDisponibles() { return vehiculosDisponibles; }
    public void setVehiculosDisponibles(long vehiculosDisponibles) { this.vehiculosDisponibles = vehiculosDisponibles; }

    public long getVehiculosFueraServicio() { return vehiculosFueraServicio; }
    public void setVehiculosFueraServicio(long vehiculosFueraServicio) { this.vehiculosFueraServicio = vehiculosFueraServicio; }

    public int getUtilizacionFlotaPct() { return utilizacionFlotaPct; }
    public void setUtilizacionFlotaPct(int utilizacionFlotaPct) { this.utilizacionFlotaPct = utilizacionFlotaPct; }

    public long getTotalViajes() { return totalViajes; }
    public void setTotalViajes(long totalViajes) { this.totalViajes = totalViajes; }

    public long getViajesPendientes() { return viajesPendientes; }
    public void setViajesPendientes(long viajesPendientes) { this.viajesPendientes = viajesPendientes; }

    public long getViajesAsignados() { return viajesAsignados; }
    public void setViajesAsignados(long viajesAsignados) { this.viajesAsignados = viajesAsignados; }

    public long getViajesEnCurso() { return viajesEnCurso; }
    public void setViajesEnCurso(long viajesEnCurso) { this.viajesEnCurso = viajesEnCurso; }

    public long getViajesConRetraso() { return viajesConRetraso; }
    public void setViajesConRetraso(long viajesConRetraso) { this.viajesConRetraso = viajesConRetraso; }

    public long getViajesFinalizados() { return viajesFinalizados; }
    public void setViajesFinalizados(long viajesFinalizados) { this.viajesFinalizados = viajesFinalizados; }

    public long getViajesCancelados() { return viajesCancelados; }
    public void setViajesCancelados(long viajesCancelados) { this.viajesCancelados = viajesCancelados; }

    public long getPasajerosTransportados() { return pasajerosTransportados; }
    public void setPasajerosTransportados(long pasajerosTransportados) { this.pasajerosTransportados = pasajerosTransportados; }

    public Double getCalificacionPromedio() { return calificacionPromedio; }
    public void setCalificacionPromedio(Double calificacionPromedio) { this.calificacionPromedio = calificacionPromedio; }

    public long getNovedadesAbiertas() { return novedadesAbiertas; }
    public void setNovedadesAbiertas(long novedadesAbiertas) { this.novedadesAbiertas = novedadesAbiertas; }

    public long getNovedadesResueltas() { return novedadesResueltas; }
    public void setNovedadesResueltas(long novedadesResueltas) { this.novedadesResueltas = novedadesResueltas; }

    public BigDecimal getCostoCombustibleTotal() { return costoCombustibleTotal; }
    public void setCostoCombustibleTotal(BigDecimal costoCombustibleTotal) { this.costoCombustibleTotal = costoCombustibleTotal; }

    public BigDecimal getLitrosCombustibleTotal() { return litrosCombustibleTotal; }
    public void setLitrosCombustibleTotal(BigDecimal litrosCombustibleTotal) { this.litrosCombustibleTotal = litrosCombustibleTotal; }

    public BigDecimal getCostoMantenimientoTotal() { return costoMantenimientoTotal; }
    public void setCostoMantenimientoTotal(BigDecimal costoMantenimientoTotal) { this.costoMantenimientoTotal = costoMantenimientoTotal; }

    public long getMantencionesProgramadas() { return mantencionesProgramadas; }
    public void setMantencionesProgramadas(long mantencionesProgramadas) { this.mantencionesProgramadas = mantencionesProgramadas; }

    public long getMantencionesEnTaller() { return mantencionesEnTaller; }
    public void setMantencionesEnTaller(long mantencionesEnTaller) { this.mantencionesEnTaller = mantencionesEnTaller; }

    public long getMantencionesRealizadas() { return mantencionesRealizadas; }
    public void setMantencionesRealizadas(long mantencionesRealizadas) { this.mantencionesRealizadas = mantencionesRealizadas; }
}
