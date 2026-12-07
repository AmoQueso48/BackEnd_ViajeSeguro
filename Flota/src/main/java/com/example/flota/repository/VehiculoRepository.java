package com.example.flota.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.flota.model.Vehiculo;

import jakarta.persistence.LockModeType;

public interface VehiculoRepository extends JpaRepository<Vehiculo, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Vehiculo e where e.id = :id")
    Optional<Vehiculo> buscarParaActualizar(@Param("id") Long id);

    List<Vehiculo> findByEstado(String estado);
}
