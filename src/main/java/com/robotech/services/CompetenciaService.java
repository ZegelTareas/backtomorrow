package com.robotech.services;

import com.robotech.models.Competencia;
import com.robotech.models.Enfrentamiento;
import com.robotech.models.Participante;
import com.robotech.repositories.CompetenciaRepository;
import com.robotech.repositories.EnfrentamientoRepository;
import com.robotech.repositories.ParticipanteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CompetenciaService {

    private final CompetenciaRepository competenciaRepository;
    private final ParticipanteRepository participanteRepository;
    private final EnfrentamientoRepository enfrentamientoRepository;
    private final com.robotech.repositories.UserRepository userRepository;

    @Cacheable(value = "competencias", key = "#torneoId")
    public List<Competencia> getCompetenciasByTorneo(Long torneoId) {
        try {
            return competenciaRepository.findByTorneoId(torneoId);
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener competencias del torneo: " + e.getMessage());
        }
    }

    @Transactional
    @CacheEvict(value = {"enfrentamientos", "ranking"}, allEntries = true)
    public List<Enfrentamiento> generarEnfrentamientos(Long competenciaId, String sistema, Long juezId) {
        try {
            Competencia competencia = competenciaRepository.findById(competenciaId)
                    .orElseThrow(() -> new RuntimeException("Competencia no encontrada con ID: " + competenciaId));

            List<Participante> participantes = participanteRepository.findByCompetenciaId(competenciaId);
            
            if (participantes == null || participantes.size() < 2) {
                throw new RuntimeException("Se necesitan al menos 2 participantes para generar enfrentamientos. Actual: " + 
                    (participantes != null ? participantes.size() : 0));
            }

            List<Enfrentamiento> enfrentamientosExistentes = enfrentamientoRepository.findByCompetenciaId(competenciaId);
            if (enfrentamientosExistentes != null && !enfrentamientosExistentes.isEmpty()) {
                enfrentamientoRepository.deleteAll(enfrentamientosExistentes);
            }

            List<Enfrentamiento> enfrentamientos;
            
            switch (sistema.toUpperCase()) {
                case "ELIMINATORIA":
                    enfrentamientos = generarEliminatoriaDirecta(participantes, competencia);
                    break;
                case "ROUND_ROBIN":
                    enfrentamientos = generarRoundRobin(participantes, competencia);
                    break;
                case "SUIZO":
                    enfrentamientos = generarSistemaSuizo(participantes, competencia, 1);
                    break;
                default:
                    throw new RuntimeException("Sistema de competencia no soportado: " + sistema + ". Use: ELIMINATORIA, ROUND_ROBIN o SUIZO");
            }

            return enfrentamientoRepository.saveAll(enfrentamientos);
            
        } catch (Exception e) {
            throw new RuntimeException("Error al generar enfrentamientos: " + e.getMessage(), e);
        }
    }

    private List<Enfrentamiento> generarEliminatoriaDirecta(List<Participante> participantes, Competencia competencia) {
        List<Participante> participantesMezclados = new ArrayList<>(participantes);
        Collections.shuffle(participantesMezclados);
        
        List<Enfrentamiento> enfrentamientos = new ArrayList<>();
        
        for (int i = 0; i < participantesMezclados.size(); i += 2) {
            if (i + 1 < participantesMezclados.size()) {
                Enfrentamiento enfrentamiento = new Enfrentamiento();
                enfrentamiento.setParticipante1(participantesMezclados.get(i));
                enfrentamiento.setParticipante2(participantesMezclados.get(i + 1));
                enfrentamiento.setCompetencia(competencia);
                enfrentamiento.setRonda("ELIMINATORIA");
                enfrentamiento.setResultado("PENDIENTE");
                enfrentamiento.setFechaEnfrentamiento(LocalDateTime.now().plusDays(1));
                
                enfrentamientos.add(enfrentamiento);
            }
        }
        
        return enfrentamientos;
    }

    private List<Enfrentamiento> generarRoundRobin(List<Participante> participantes, Competencia competencia) {
        List<Enfrentamiento> enfrentamientos = new ArrayList<>();
        
        for (int i = 0; i < participantes.size(); i++) {
            for (int j = i + 1; j < participantes.size(); j++) {
                Enfrentamiento enfrentamiento = new Enfrentamiento();
                enfrentamiento.setParticipante1(participantes.get(i));
                enfrentamiento.setParticipante2(participantes.get(j));
                enfrentamiento.setCompetencia(competencia);
                enfrentamiento.setRonda("ROUND_ROBIN");
                enfrentamiento.setResultado("PENDIENTE");
                enfrentamiento.setFechaEnfrentamiento(LocalDateTime.now().plusDays(1));
                
                enfrentamientos.add(enfrentamiento);
            }
        }
        
        return enfrentamientos;
    }

    private List<Enfrentamiento> generarSistemaSuizo(List<Participante> participantes, Competencia competencia, int ronda) {
        participantes.sort((p1, p2) -> Integer.compare(p2.getPuntuacionTotal(), p1.getPuntuacionTotal()));
        
        List<Enfrentamiento> enfrentamientos = new ArrayList<>();
        List<Participante> participantesDisponibles = new ArrayList<>(participantes);
        
        while (participantesDisponibles.size() >= 2) {
            Participante p1 = participantesDisponibles.get(0);
            Participante p2 = participantesDisponibles.get(1);
            
            Enfrentamiento enfrentamiento = new Enfrentamiento();
            enfrentamiento.setParticipante1(p1);
            enfrentamiento.setParticipante2(p2);
            enfrentamiento.setCompetencia(competencia);
            enfrentamiento.setRonda("SUIZO_RONDA_" + ronda);
            enfrentamiento.setResultado("PENDIENTE");
            enfrentamiento.setFechaEnfrentamiento(LocalDateTime.now().plusDays(1));
            
            enfrentamientos.add(enfrentamiento);
            participantesDisponibles.remove(0);
            participantesDisponibles.remove(0);
        }
        
        return enfrentamientos;
    }

    @Transactional
    @CacheEvict(value = {"enfrentamientos", "ranking"}, allEntries = true)
    public Enfrentamiento registrarResultado(Long enfrentamientoId, Integer puntos1, Integer puntos2, Long juezId) {
        try {
            Enfrentamiento enfrentamiento = enfrentamientoRepository.findById(enfrentamientoId)
                    .orElseThrow(() -> new RuntimeException("Enfrentamiento no encontrado con ID: " + enfrentamientoId));

            var juez = userRepository.findById(juezId)
                    .orElseThrow(() -> new RuntimeException("Juez no encontrado con ID: " + juezId));

            boolean esJuez = juez.getRoles().stream()
                    .anyMatch(role -> "ROLE_JUDGE".equals(role.getNombre()));
            
            if (!esJuez) {
                throw new RuntimeException("El usuario no tiene permisos de juez");
            }

            enfrentamiento.setPuntosParticipante1(puntos1 != null ? puntos1 : 0);
            enfrentamiento.setPuntosParticipante2(puntos2 != null ? puntos2 : 0);
            enfrentamiento.setJuez(juez);
            enfrentamiento.setFechaEnfrentamiento(LocalDateTime.now());

            String resultado;
            if (puntos1 > puntos2) {
                resultado = "GANA_1";
                actualizarEstadisticasParticipante(enfrentamiento.getParticipante1(), true, false, false, puntos1);
                actualizarEstadisticasParticipante(enfrentamiento.getParticipante2(), false, true, false, puntos2);
            } else if (puntos2 > puntos1) {
                resultado = "GANA_2";
                actualizarEstadisticasParticipante(enfrentamiento.getParticipante1(), false, true, false, puntos1);
                actualizarEstadisticasParticipante(enfrentamiento.getParticipante2(), true, false, false, puntos2);
            } else {
                resultado = "EMPATE";
                actualizarEstadisticasParticipante(enfrentamiento.getParticipante1(), false, false, true, puntos1);
                actualizarEstadisticasParticipante(enfrentamiento.getParticipante2(), false, false, true, puntos2);
            }
            
            enfrentamiento.setResultado(resultado);
            return enfrentamientoRepository.save(enfrentamiento);
            
        } catch (Exception e) {
            throw new RuntimeException("Error al registrar resultado: " + e.getMessage(), e);
        }
    }

    private void actualizarEstadisticasParticipante(Participante participante, boolean ganado, boolean perdido, boolean empatado, Integer puntos) {
        if (ganado) participante.setPartidosGanados(participante.getPartidosGanados() + 1);
        if (perdido) participante.setPartidosPerdidos(participante.getPartidosPerdidos() + 1);
        if (empatado) participante.setPartidosEmpatados(participante.getPartidosEmpatados() + 1);
        
        participante.setPuntuacionTotal(participante.getPuntuacionTotal() + (puntos != null ? puntos : 0));
        participanteRepository.save(participante);
    }

    @Cacheable(value = "enfrentamientos", key = "#competenciaId")
    public List<Enfrentamiento> getEnfrentamientosByCompetencia(Long competenciaId) {
        try {
            return enfrentamientoRepository.findByCompetenciaId(competenciaId);
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener enfrentamientos: " + e.getMessage());
        }
    }
}