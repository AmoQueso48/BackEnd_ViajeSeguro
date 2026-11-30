package com.example.com.transporte.repository;

import com.example.com.transporte.model.Vehiculo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.List;

public interface VehiculoRepository extends JpaRepository<Vehiculo, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Vehiculo e where e.id = :id")
    java.util.Optional<Vehiculo> buscarParaActualizar(@Param("id") Long id);
    List<Vehiculo> findByEstado(String estado);
}
