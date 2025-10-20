package com.robotech.repositories;

import com.robotech.models.Enfrentamiento;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EnfrentamientoRepository extends JpaRepository<Enfrentamiento, Long> {
    List<Enfrentamiento> findByCompetenciaId(Long competenciaId);
    List<Enfrentamiento> findByCompetenciaIdAndRonda(Long competenciaId, String ronda);
}