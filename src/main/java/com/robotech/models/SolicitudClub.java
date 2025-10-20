package com.robotech.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Table(name = "solicitudes_club")
@Getter
@Setter
public class SolicitudClub {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private User usuario;

    @ManyToOne
    @JoinColumn(name = "club_id")
    private Club club;

    private String estado; // PENDIENTE, APROBADA, RECHAZADA
    private String mensaje; // Mensaje opcional del usuario
    private LocalDateTime fechaSolicitud;
    private LocalDateTime fechaRevision;

    @ManyToOne
    @JoinColumn(name = "revisado_por_id")
    private User revisadoPor; // Club owner que revisó
}