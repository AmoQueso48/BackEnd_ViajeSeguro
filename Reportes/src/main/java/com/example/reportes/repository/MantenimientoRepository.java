package com.example.reportes.repository;

import java.math.BigDecimal;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.reportes.model.Mantenimiento;

public interface MantenimientoRepository extends JpaRepository<Mantenimiento, Long> {

    long countByEstado(String estado);

    @Query("select coalesce(sum(m.costo), 0) from Mantenimiento m where m.costo is not null")
    BigDecimal sumarCosto();
}
