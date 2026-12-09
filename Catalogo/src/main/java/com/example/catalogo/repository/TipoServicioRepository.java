package com.example.catalogo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.catalogo.model.TipoServicio;

import jakarta.persistence.LockModeType;

public interface TipoServicioRepository extends JpaRepository<TipoServicio, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from TipoServicio e where e.id = :id")
    Optional<TipoServicio> buscarParaActualizar(@Param("id") Long id);

    boolean existsByCodigo(String codigo);

    Optional<TipoServicio> findByCodigoAndActivoTrue(String codigo);
}
