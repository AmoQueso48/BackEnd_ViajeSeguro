package com.example.operaciones.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.operaciones.model.Novedad;

import jakarta.persistence.LockModeType;

public interface NovedadRepository extends JpaRepository<Novedad, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Novedad e where e.id = :id")
    Optional<Novedad> buscarParaActualizar(@Param("id") Long id);
}
