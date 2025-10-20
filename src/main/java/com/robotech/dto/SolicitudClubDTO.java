package com.robotech.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class SolicitudClubDTO {
    private Long id;
    private Long usuarioId;
    private String usuarioNombre;
    private String usuarioEmail;
    private String usuarioFoto;
    private Long clubId;
    private String clubNombre;
    private String estado;
    private String mensaje;
    private LocalDateTime fechaSolicitud;
}