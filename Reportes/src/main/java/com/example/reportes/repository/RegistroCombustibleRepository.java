package com.example.reportes.repository;

import java.math.BigDecimal;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.reportes.model.RegistroCombustible;

public interface RegistroCombustibleRepository extends JpaRepository<RegistroCombustible, Long> {

    @Query("select coalesce(sum(r.costo), 0) from RegistroCombustible r")
    BigDecimal sumarCosto();

    @Query("select coalesce(sum(r.litros), 0) from RegistroCombustible r")
    BigDecimal sumarLitros();
}
