package com.robotech.services;

import com.robotech.dto.SolicitudClubDTO;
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
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SolicitudService {

    private final SolicitudClubRepository solicitudClubRepository;
    private final UserRepository userRepository;
    private final ClubRepository clubRepository;
    private final com.robotech.repositories.RoleRepository roleRepository;

    public List<SolicitudClubDTO> getSolicitudesByClub(Long clubId) {
        List<SolicitudClub> solicitudes = solicitudClubRepository.findByClubIdAndEstado(clubId, "PENDIENTE");
        return solicitudes.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    public List<SolicitudClubDTO> getSolicitudesByUsuario(Long usuarioId) {
        List<SolicitudClub> solicitudes = solicitudClubRepository.findByUsuarioId(usuarioId);
        return solicitudes.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    @Transactional
    public SolicitudClub crearSolicitud(Long usuarioId, Long clubId, String mensaje) {
        if (solicitudClubRepository.findByUsuarioIdAndClubId(usuarioId, clubId).isPresent()) {
            throw new RuntimeException("Ya tienes una solicitud pendiente para este club");
        }

        User usuario = userRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new RuntimeException("Club no encontrado"));

        SolicitudClub solicitud = new SolicitudClub();
        solicitud.setUsuario(usuario);
        solicitud.setClub(club);
        solicitud.setEstado("PENDIENTE");
        solicitud.setMensaje(mensaje);
        solicitud.setFechaSolicitud(LocalDateTime.now());

        return solicitudClubRepository.save(solicitud);
    }

    @Transactional
    public SolicitudClub procesarSolicitud(Long solicitudId, String estado, User revisadoPor) {
        SolicitudClub solicitud = solicitudClubRepository.findById(solicitudId)
                .orElseThrow(() -> new RuntimeException("Solicitud no encontrada"));

        if (!solicitud.getClub().getOwner().getId().equals(revisadoPor.getId())) {
            throw new RuntimeException("No tienes permisos para procesar esta solicitud");
        }

        solicitud.setEstado(estado);
        solicitud.setFechaRevision(LocalDateTime.now());
        solicitud.setRevisadoPor(revisadoPor);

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

    private SolicitudClubDTO convertToDTO(SolicitudClub solicitud) {
        SolicitudClubDTO dto = new SolicitudClubDTO();
        dto.setId(solicitud.getId());
        dto.setUsuarioId(solicitud.getUsuario().getId());
        dto.setUsuarioNombre(solicitud.getUsuario().getNombre() + " " + solicitud.getUsuario().getApellido());
        dto.setUsuarioEmail(solicitud.getUsuario().getEmail());
        dto.setUsuarioFoto(solicitud.getUsuario().getFotoPerfil());
        dto.setClubId(solicitud.getClub().getId());
        dto.setClubNombre(solicitud.getClub().getNombre());
        dto.setEstado(solicitud.getEstado());
        dto.setMensaje(solicitud.getMensaje());
        dto.setFechaSolicitud(solicitud.getFechaSolicitud());
        return dto;
    }
}