package com.example.reportes.repository;

import com.example.reportes.model.Vehiculo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VehiculoRepository extends JpaRepository<Vehiculo, Long> {

    long countByEstado(String estado);
}
