package com.robotech.repositories;

import com.robotech.models.SolicitudClub;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface SolicitudClubRepository extends JpaRepository<SolicitudClub, Long> {
    List<SolicitudClub> findByClubIdAndEstado(Long clubId, String estado);
    List<SolicitudClub> findByUsuarioId(Long usuarioId);
    Optional<SolicitudClub> findByUsuarioIdAndClubId(Long usuarioId, Long clubId);
    
    @Query("SELECT s FROM SolicitudClub s WHERE s.club.owner.id = :ownerId AND s.estado = 'PENDIENTE'")
    List<SolicitudClub> findSolicitudesPendientesByOwner(Long ownerId);
}