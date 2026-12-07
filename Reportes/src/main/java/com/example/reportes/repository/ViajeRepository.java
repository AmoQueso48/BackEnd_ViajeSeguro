package com.example.reportes.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.reportes.model.Viaje;

public interface ViajeRepository extends JpaRepository<Viaje, Long> {

    long countByEstado(String estado);

    @Query("select coalesce(sum(v.cantidadPasajeros), 0) from Viaje v where v.estado = :estado")
    long sumarPasajerosPorEstado(@Param("estado") String estado);

    @Query("select avg(v.calificacion) from Viaje v where v.calificacion is not null")
    Double promedioCalificacion();
}
