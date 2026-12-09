package com.example.operaciones.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.operaciones.model.Viaje;

import jakarta.persistence.LockModeType;

public interface ViajeRepository extends JpaRepository<Viaje, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Viaje e where e.id = :id")
    Optional<Viaje> buscarParaActualizar(@Param("id") Long id);

    @Query(value = "select precio_base + precio_por_km * :km from tipos_servicio where codigo = :codigo and activo = true", nativeQuery = true)
    Optional<BigDecimal> calcularCosto(@Param("codigo") String codigo, @Param("km") BigDecimal km);

    List<Viaje> findByEstado(String estado);

    List<Viaje> findByClienteId(Long clienteId);

    List<Viaje> findByConductorId(Long conductorId);
}
