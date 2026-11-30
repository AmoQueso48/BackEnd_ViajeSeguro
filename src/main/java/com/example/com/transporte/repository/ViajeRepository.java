package com.example.com.transporte.repository;

import com.example.com.transporte.model.Viaje;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.List;

public interface ViajeRepository extends JpaRepository<Viaje, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Viaje e where e.id = :id")
    java.util.Optional<Viaje> buscarParaActualizar(@Param("id") Long id);
    boolean existsByVehiculoId(Long vehiculoId);
    List<Viaje> findByEstado(String estado);
    List<Viaje> findByClienteId(Long clienteId);
    List<Viaje> findByConductorId(Long conductorId);
}
