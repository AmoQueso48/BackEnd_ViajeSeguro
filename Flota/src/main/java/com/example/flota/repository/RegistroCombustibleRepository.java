package com.example.flota.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.flota.model.RegistroCombustible;

import jakarta.persistence.LockModeType;

public interface RegistroCombustibleRepository extends JpaRepository<RegistroCombustible, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from RegistroCombustible e where e.id = :id")
    Optional<RegistroCombustible> buscarParaActualizar(@Param("id") Long id);

    boolean existsByVehiculoId(Long id);

    List<RegistroCombustible> findAllByOrderByFechaDesc();
}
