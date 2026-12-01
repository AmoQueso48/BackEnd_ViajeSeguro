package com.example.com.transporte.repository;

import com.example.com.transporte.model.RegistroCombustible;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RegistroCombustibleRepository extends JpaRepository<RegistroCombustible, Long> {
    boolean existsByVehiculoId(Long id);
}
