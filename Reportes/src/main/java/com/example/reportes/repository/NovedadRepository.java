package com.example.reportes.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.reportes.model.Novedad;

public interface NovedadRepository extends JpaRepository<Novedad, Long> {

    long countByEstado(String estado);
}
