package com.robotech.repositories;

import com.robotech.models.Competencia;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CompetenciaRepository extends JpaRepository<Competencia, Long> {
    List<Competencia> findByTorneoId(Long torneoId);
}