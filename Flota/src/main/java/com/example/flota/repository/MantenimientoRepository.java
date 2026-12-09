package com.example.flota.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.flota.model.Mantenimiento;

import jakarta.persistence.LockModeType;

public interface MantenimientoRepository extends JpaRepository<Mantenimiento, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Mantenimiento e where e.id = :id")
    Optional<Mantenimiento> buscarParaActualizar(@Param("id") Long id);

    List<Mantenimiento> findByVehiculoIdOrderByFechaDesc(Long vehiculoId);

    boolean existsByVehiculoId(Long vehiculoId);
}
