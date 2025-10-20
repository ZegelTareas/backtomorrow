package com.robotech.controllers;

import com.robotech.models.Club;
import com.robotech.services.ClubService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clubs")
@RequiredArgsConstructor
@Tag(name = "Clubs", description = "Gestión de clubs de robótica")
@SecurityRequirement(name = "bearerAuth")
public class ClubController {

    private final ClubService clubService;
    private final com.robotech.repositories.UserRepository userRepository;

    @Operation(summary = "Obtener todos los clubs", description = "Retorna la lista de todos los clubs disponibles")
    @GetMapping
    public List<Club> getAllClubs() {
        return clubService.getAllClubs();
    }

    @Operation(summary = "Crear club", description = "Crea un nuevo club (requiere rol CLUB_OWNER)")
    @PostMapping
    public ResponseEntity<Club> createClub(@RequestBody Club club) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        var user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        
        return ResponseEntity.ok(clubService.createClub(club, user.getId()));
    }

    @Operation(summary = "Obtener mi club", description = "Obtiene el club del usuario autenticado (CLUB_OWNER)")
    @GetMapping("/my-club")
    public ResponseEntity<Club> getMyClub() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        var user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        
        Club club = clubService.getClubByOwner(user.getId());
        return ResponseEntity.ok(club);
    }

    @Operation(summary = "Endpoint de prueba", description = "Endpoint simple para probar la conexión")
    @GetMapping("/test")
    public String test() {
        return "Club endpoint funcionando - " + java.time.LocalDateTime.now();
    }
}