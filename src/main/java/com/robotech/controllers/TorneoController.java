package com.robotech.controllers;

import com.robotech.models.Participante;
import com.robotech.models.Torneo;
import com.robotech.services.TorneoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/torneos")
@RequiredArgsConstructor
public class TorneoController {

    private final TorneoService torneoService;

    @GetMapping
    public List<Torneo> getAllTorneos() {
        return torneoService.getAllTorneos();
    }

    @GetMapping("/activos")
    public List<Torneo> getTorneosActivos() {
        return torneoService.getTorneosActivos();
    }

    @PostMapping
    public ResponseEntity<Torneo> createTorneo(@RequestBody Torneo torneo) {
        return ResponseEntity.ok(torneoService.createTorneo(torneo));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Torneo> updateTorneo(@PathVariable Long id, @RequestBody Torneo torneo) {
        return ResponseEntity.ok(torneoService.updateTorneo(id, torneo));
    }

    @PostMapping("/{torneoId}/competencias/{competenciaId}/unirse")
    public ResponseEntity<Participante> unirseATorneo(
            @PathVariable Long torneoId,
            @PathVariable Long competenciaId,
            @RequestBody Map<String, String> request) {
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long usuarioId = getCurrentUserId(authentication);
        
        String nombreRobot = request.get("nombreRobot");
        String descripcionRobot = request.get("descripcionRobot");
        
        return ResponseEntity.ok(torneoService.unirseATorneo(
            torneoId, competenciaId, usuarioId, nombreRobot, descripcionRobot));
    }

    @GetMapping("/{id}/ranking")
    public List<Participante> getRanking(@PathVariable Long id) {
        return torneoService.getRankingByTorneo(id);
    }

    private Long getCurrentUserId(Authentication authentication) {
        // Para pruebas, retornar ID del admin
        return 1L;
    }
}