package com.robotech.services;

import com.robotech.models.Club;
import com.robotech.models.SolicitudClub;
import com.robotech.models.User;
import com.robotech.repositories.ClubRepository;
import com.robotech.repositories.SolicitudClubRepository;
import com.robotech.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ClubService {

    private final ClubRepository clubRepository;
    private final UserRepository userRepository;
    private final SolicitudClubRepository solicitudClubRepository;
    private final com.robotech.repositories.RoleRepository roleRepository;

    public List<Club> getAllClubs() {
        return clubRepository.findAll();
    }

    public Club createClub(Club club, Long ownerId) {
        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        
        club.setOwner(owner);
        return clubRepository.save(club);
    }

    public Club getClubByOwner(Long ownerId) {
        return clubRepository.findClubByOwner(ownerId)
                .orElseThrow(() -> new RuntimeException("No se encontró club para este owner"));
    }

    public List<SolicitudClub> getSolicitudesPendientesByOwner(Long ownerId) {
        return solicitudClubRepository.findSolicitudesPendientesByOwner(ownerId);
    }

    @Transactional
    public SolicitudClub procesarSolicitud(Long solicitudId, String estado, Long ownerId) {
        SolicitudClub solicitud = solicitudClubRepository.findById(solicitudId)
                .orElseThrow(() -> new RuntimeException("Solicitud no encontrada"));

        if (!solicitud.getClub().getOwner().getId().equals(ownerId)) {
            throw new RuntimeException("No tienes permisos para procesar esta solicitud");
        }

        solicitud.setEstado(estado);
        solicitud.setFechaRevision(LocalDateTime.now());
        solicitud.setRevisadoPor(userRepository.findById(ownerId).orElse(null));

        if ("APROBADA".equals(estado)) {
            User usuario = solicitud.getUsuario();
            usuario.setClub(solicitud.getClub());
            usuario.setEstado("APROBADO");
            
            boolean hasCompetitorRole = usuario.getRoles().stream()
                    .anyMatch(role -> "ROLE_COMPETITOR".equals(role.getNombre()));
            
            if (!hasCompetitorRole) {
                roleRepository.findByNombre("ROLE_COMPETITOR").ifPresent(role -> 
                    usuario.getRoles().add(role));
            }
            
            userRepository.save(usuario);
        }

        return solicitudClubRepository.save(solicitud);
    }
}