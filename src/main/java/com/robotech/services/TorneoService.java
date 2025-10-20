package com.robotech.services;

import com.robotech.models.*;
import com.robotech.repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TorneoService {

    private final TorneoRepository torneoRepository;
    private final CompetenciaRepository competenciaRepository;
    private final ParticipanteRepository participanteRepository;
    private final UserRepository userRepository;

    public List<Torneo> getAllTorneos() {
        return torneoRepository.findAll();
    }

    public List<Torneo> getTorneosActivos() {
        return torneoRepository.findTorneosActivos();
    }

    public Torneo createTorneo(Torneo torneo) {
        return torneoRepository.save(torneo);
    }

    public Torneo updateTorneo(Long id, Torneo torneo) {
        Torneo existing = torneoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Torneo no encontrado"));
        
        existing.setNombre(torneo.getNombre());
        existing.setDescripcion(torneo.getDescripcion());
        existing.setFechaInicio(torneo.getFechaInicio());
        existing.setFechaFin(torneo.getFechaFin());
        existing.setEstado(torneo.getEstado());
        existing.setMaxParticipantes(torneo.getMaxParticipantes());
        existing.setCategorias(torneo.getCategorias());
        
        return torneoRepository.save(existing);
    }

    @Transactional
    public Participante unirseATorneo(Long torneoId, Long competenciaId, Long usuarioId, String nombreRobot, String descripcionRobot) {
        User usuario = userRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        
        // Verificar que el usuario está aprobado y tiene club
        if (!"APROBADO".equals(usuario.getEstado()) || usuario.getClub() == null) {
            throw new RuntimeException("El usuario debe estar aprobado y tener un club para unirse a torneos");
        }

        Competencia competencia = competenciaRepository.findById(competenciaId)
                .orElseThrow(() -> new RuntimeException("Competencia no encontrada"));

        // Verificar que la competencia pertenece al torneo
        if (!competencia.getTorneo().getId().equals(torneoId)) {
            throw new RuntimeException("La competencia no pertenece a este torneo");
        }

        // Verificar si ya está participando
        if (participanteRepository.findByUsuarioIdAndCompetenciaId(usuarioId, competenciaId).isPresent()) {
            throw new RuntimeException("Ya estás participando en esta competencia");
        }

        Participante participante = new Participante();
        participante.setUsuario(usuario);
        participante.setCompetencia(competencia);
        participante.setNombreRobot(nombreRobot);
        participante.setDescripcionRobot(descripcionRobot);
        participante.setPuntuacionTotal(0);
        participante.setPartidosGanados(0);
        participante.setPartidosPerdidos(0);
        participante.setPartidosEmpatados(0);

        return participanteRepository.save(participante);
    }

    public List<Participante> getRankingByTorneo(Long torneoId) {
        return participanteRepository.findRankingByTorneo(torneoId);
    }
}