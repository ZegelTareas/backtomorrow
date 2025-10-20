package com.robotech.controllers;

import com.robotech.dto.SolicitudClubDTO;
import com.robotech.models.SolicitudClub;
import com.robotech.models.User;
import com.robotech.services.SolicitudService;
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
@RequestMapping("/api/solicitudes")
@RequiredArgsConstructor
@Tag(name = "Solicitudes", description = "Gestión de solicitudes de unión a clubs")
@SecurityRequirement(name = "bearerAuth")
public class SolicitudController {

    private final SolicitudService solicitudService;
    private final com.robotech.repositories.UserRepository userRepository;
    private final com.robotech.repositories.ClubRepository clubRepository;

    @Operation(summary = "Obtener solicitudes de mi club", description = "Obtiene las solicitudes pendientes del club del usuario autenticado (CLUB_OWNER)")
    @GetMapping("/mi-club")
    public List<SolicitudClubDTO> getSolicitudesDeMiClub() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User usuario = getCurrentUser(authentication);
        
        if (usuario.getClub() == null || !usuario.getClub().getOwner().getId().equals(usuario.getId())) {
            throw new RuntimeException("No eres dueño de ningún club");
        }
        
        return solicitudService.getSolicitudesByClub(usuario.getClub().getId());
    }

    @Operation(summary = "Obtener mis solicitudes", description = "Obtiene las solicitudes del usuario autenticado")
    @GetMapping("/mis-solicitudes")
    public List<SolicitudClubDTO> getMisSolicitudes() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User usuario = getCurrentUser(authentication);
        return solicitudService.getSolicitudesByUsuario(usuario.getId());
    }

    @Operation(summary = "Crear solicitud", description = "Crea una nueva solicitud para unirse a un club")
    @PostMapping
    public ResponseEntity<SolicitudClub> crearSolicitud(@RequestBody CrearSolicitudRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User usuario = getCurrentUser(authentication);
        
        if (usuario.getClub() != null) {
            throw new RuntimeException("Ya perteneces a un club");
        }

        SolicitudClub solicitud = solicitudService.crearSolicitud(
            usuario.getId(), 
            request.getClubId(), 
            request.getMensaje()
        );
        
        solicitud.setClub(clubRepository.findById(request.getClubId())
                .orElseThrow(() -> new RuntimeException("Club no encontrado")));
        
        return ResponseEntity.ok(solicitud);
    }

    @Operation(summary = "Aprobar solicitud", description = "Aprueba una solicitud de unión al club (CLUB_OWNER)")
    @PutMapping("/{solicitudId}/aprobar")
    public ResponseEntity<SolicitudClub> aprobarSolicitud(@PathVariable Long solicitudId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User usuario = getCurrentUser(authentication);
        
        SolicitudClub solicitud = solicitudService.procesarSolicitud(solicitudId, "APROBADA", usuario);
        return ResponseEntity.ok(solicitud);
    }

    @Operation(summary = "Rechazar solicitud", description = "Rechaza una solicitud de unión al club (CLUB_OWNER)")
    @PutMapping("/{solicitudId}/rechazar")
    public ResponseEntity<SolicitudClub> rechazarSolicitud(@PathVariable Long solicitudId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User usuario = getCurrentUser(authentication);
        
        SolicitudClub solicitud = solicitudService.procesarSolicitud(solicitudId, "RECHAZADA", usuario);
        return ResponseEntity.ok(solicitud);
    }

    @Operation(summary = "Endpoint de prueba", description = "Verifica que el servicio de solicitudes funciona")
    @GetMapping("/test")
    public String test() {
        return "Solicitudes endpoint funcionando - " + java.time.LocalDateTime.now();
    }

    private User getCurrentUser(Authentication authentication) {
        String email = authentication.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    }

    @lombok.Data
    public static class CrearSolicitudRequest {
        private Long clubId;
        private String mensaje;
    }
}