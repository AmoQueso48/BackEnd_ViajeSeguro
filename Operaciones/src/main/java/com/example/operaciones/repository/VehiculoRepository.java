package com.example.operaciones.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.operaciones.model.Vehiculo;

import jakarta.persistence.LockModeType;

public interface VehiculoRepository extends JpaRepository<Vehiculo, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Vehiculo e where e.id = :id")
    Optional<Vehiculo> buscarParaActualizar(@Param("id") Long id);
}
