package com.robotech.repositories;

import com.robotech.models.Participante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface ParticipanteRepository extends JpaRepository<Participante, Long> {
    List<Participante> findByCompetenciaId(Long competenciaId);
    Optional<Participante> findByUsuarioIdAndCompetenciaId(Long usuarioId, Long competenciaId);
    
    @Query("SELECT p FROM Participante p WHERE p.competencia.torneo.id = :torneoId ORDER BY p.puntuacionTotal DESC")
    List<Participante> findRankingByTorneo(Long torneoId);
}