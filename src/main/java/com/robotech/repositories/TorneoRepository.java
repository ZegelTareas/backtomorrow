package com.robotech.repositories;

import com.robotech.models.Torneo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface TorneoRepository extends JpaRepository<Torneo, Long> {
    List<Torneo> findByEstado(String estado);
    
    @Query("SELECT t FROM Torneo t WHERE t.estado IN ('PLANIFICADO', 'ACTIVO')")
    List<Torneo> findTorneosActivos();
}