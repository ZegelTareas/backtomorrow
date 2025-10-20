package com.robotech.controllers;

import com.robotech.models.Competencia;
import com.robotech.models.Enfrentamiento;
import com.robotech.models.Participante;
import com.robotech.services.CompetenciaService;
import com.robotech.services.RankingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/competencias")
@RequiredArgsConstructor
@Tag(name = "Competencias", description = "Gestión de competencias y enfrentamientos")
public class CompetenciaController {

    private final CompetenciaService competenciaService;
    private final RankingService rankingService;
    private final com.robotech.repositories.UserRepository userRepository;

    @Operation(summary = "Obtener competencias por torneo", description = "Retorna todas las competencias de un torneo específico")
    @GetMapping("/torneo/{torneoId}")
    public ResponseEntity<List<Competencia>> getCompetenciasByTorneo(@PathVariable Long torneoId) {
        try {
            List<Competencia> competencias = competenciaService.getCompetenciasByTorneo(torneoId);
            return ResponseEntity.ok(competencias);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @Operation(summary = "Generar enfrentamientos", description = "Genera enfrentamientos para una competencia usando el sistema especificado")
    @PostMapping("/{competenciaId}/enfrentamientos/generar")
    public ResponseEntity<?> generarEnfrentamientos(
            @PathVariable Long competenciaId,
            @RequestBody Map<String, String> request) {
        
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            Long juezId = getCurrentUserId(authentication);
            
            String sistema = request.get("sistema");
            if (sistema == null || sistema.trim().isEmpty()) {
                return ResponseEntity.badRequest().body("El campo 'sistema' es requerido (ELIMINATORIA, ROUND_ROBIN, SUIZO)");
            }
            
            List<Enfrentamiento> enfrentamientos = competenciaService.generarEnfrentamientos(competenciaId, sistema, juezId);
            return ResponseEntity.ok(enfrentamientos);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    @Operation(summary = "Registrar resultado", description = "Registra el resultado de un enfrentamiento")
    @PutMapping("/enfrentamientos/{enfrentamientoId}/resultado")
    public ResponseEntity<?> registrarResultado(
            @PathVariable Long enfrentamientoId,
            @RequestBody Map<String, Integer> resultado) {
        
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            Long juezId = getCurrentUserId(authentication);
            
            Integer puntos1 = resultado.get("puntos1");
            Integer puntos2 = resultado.get("puntos2");
            
            if (puntos1 == null || puntos2 == null) {
                return ResponseEntity.badRequest().body("Los campos 'puntos1' y 'puntos2' son requeridos");
            }
            
            Enfrentamiento enfrentamiento = competenciaService.registrarResultado(enfrentamientoId, puntos1, puntos2, juezId);
            return ResponseEntity.ok(enfrentamiento);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    @Operation(summary = "Obtener enfrentamientos", description = "Obtiene todos los enfrentamientos de una competencia")
    @GetMapping("/{competenciaId}/enfrentamientos")
    public ResponseEntity<List<Enfrentamiento>> getEnfrentamientos(@PathVariable Long competenciaId) {
        try {
            List<Enfrentamiento> enfrentamientos = competenciaService.getEnfrentamientosByCompetencia(competenciaId);
            return ResponseEntity.ok(enfrentamientos);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @Operation(summary = "Obtener ranking", description = "Obtiene el ranking de una competencia")
    @GetMapping("/{competenciaId}/ranking")
    public ResponseEntity<List<Participante>> getRankingCompetencia(@PathVariable Long competenciaId) {
        try {
            List<Participante> ranking = rankingService.calcularRankingPorCompetencia(competenciaId);
            return ResponseEntity.ok(ranking);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @Operation(summary = "Endpoint de prueba", description = "Verifica que el servicio de competencias funciona")
    @GetMapping("/test")
    public String test() {
        return "Competencias endpoint funcionando - " + java.time.LocalDateTime.now();
    }

    private Long getCurrentUserId(Authentication authentication) {
        try {
            String email = authentication.getName();
            var user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
            return user.getId();
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener ID del usuario: " + e.getMessage());
        }
    }
}