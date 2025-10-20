package com.robotech.services;

import com.robotech.models.Enfrentamiento;
import com.robotech.models.Participante;
import com.robotech.repositories.EnfrentamientoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TournamentBracketService {

    private final EnfrentamientoRepository enfrentamientoRepository;

    public List<Enfrentamiento> generarEliminatoriaDirecta(List<Participante> participantes, Long competenciaId, Long juezId) {
        if (participantes.size() < 2) {
            throw new RuntimeException("Se necesitan al menos 2 participantes para generar eliminatoria");
        }

        // Mezclar participantes para emparejamiento aleatorio
        List<Participante> participantesMezclados = new ArrayList<>(participantes);
        Collections.shuffle(participantesMezclados);

        List<Enfrentamiento> enfrentamientos = new ArrayList<>();

        for (int i = 0; i < participantesMezclados.size(); i += 2) {
            if (i + 1 < participantesMezclados.size()) {
                Enfrentamiento enfrentamiento = new Enfrentamiento();
                enfrentamiento.setParticipante1(participantesMezclados.get(i));
                enfrentamiento.setParticipante2(participantesMezclados.get(i + 1));
                enfrentamiento.setRonda("ELIMINATORIA");
                enfrentamiento.setResultado("PENDIENTE");
                enfrentamiento.setFechaEnfrentamiento(LocalDateTime.now().plusDays(1));
                
                enfrentamientos.add(enfrentamientoRepository.save(enfrentamiento));
            }
        }

        return enfrentamientos;
    }

    public List<Enfrentamiento> generarRoundRobin(List<Participante> participantes, Long competenciaId, Long juezId) {
        if (participantes.size() < 2) {
            throw new RuntimeException("Se necesitan al menos 2 participantes para round robin");
        }

        List<Enfrentamiento> enfrentamientos = new ArrayList<>();

        for (int i = 0; i < participantes.size(); i++) {
            for (int j = i + 1; j < participantes.size(); j++) {
                Enfrentamiento enfrentamiento = new Enfrentamiento();
                enfrentamiento.setParticipante1(participantes.get(i));
                enfrentamiento.setParticipante2(participantes.get(j));
                enfrentamiento.setRonda("ROUND_ROBIN");
                enfrentamiento.setResultado("PENDIENTE");
                enfrentamiento.setFechaEnfrentamiento(LocalDateTime.now().plusDays(1));
                
                enfrentamientos.add(enfrentamientoRepository.save(enfrentamiento));
            }
        }

        return enfrentamientos;
    }

    public List<Enfrentamiento> generarSistemaSuizo(List<Participante> participantes, int ronda, Long competenciaId, Long juezId) {
        if (participantes.size() < 2) {
            throw new RuntimeException("Se necesitan al menos 2 participantes para sistema suizo");
        }

        // Ordenar por puntuación (para emparejar similares)
        participantes.sort((p1, p2) -> Integer.compare(p2.getPuntuacionTotal(), p1.getPuntuacionTotal()));

        List<Enfrentamiento> enfrentamientos = new ArrayList<>();
        List<Participante> participantesDisponibles = new ArrayList<>(participantes);

        while (participantesDisponibles.size() >= 2) {
            Participante p1 = participantesDisponibles.get(0);
            Participante p2 = participantesDisponibles.get(1);

            Enfrentamiento enfrentamiento = new Enfrentamiento();
            enfrentamiento.setParticipante1(p1);
            enfrentamiento.setParticipante2(p2);
            enfrentamiento.setRonda("SUIZO_RONDA_" + ronda);
            enfrentamiento.setResultado("PENDIENTE");
            enfrentamiento.setFechaEnfrentamiento(LocalDateTime.now().plusDays(1));
            
            enfrentamientos.add(enfrentamientoRepository.save(enfrentamiento));

            participantesDisponibles.remove(0);
            participantesDisponibles.remove(0);
        }

        return enfrentamientos;
    }
}