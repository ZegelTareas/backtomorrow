package com.robotech.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "participantes")
@Getter
@Setter
public class Participante {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private User usuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "competencia_id")
    private Competencia competencia;

    private String nombreRobot;
    private String descripcionRobot;
    private String fotoRobot;
    private Integer puntuacionTotal = 0;
    private Integer partidosGanados = 0;
    private Integer partidosPerdidos = 0;
    private Integer partidosEmpatados = 0;

    public Participante() {
    }

    public Participante(User usuario, Competencia competencia, String nombreRobot, String descripcionRobot) {
        this.usuario = usuario;
        this.competencia = competencia;
        this.nombreRobot = nombreRobot;
        this.descripcionRobot = descripcionRobot;
        this.puntuacionTotal = 0;
        this.partidosGanados = 0;
        this.partidosPerdidos = 0;
        this.partidosEmpatados = 0;
    }
}