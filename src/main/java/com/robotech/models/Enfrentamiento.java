package com.robotech.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Table(name = "enfrentamientos")
@Getter
@Setter
public class Enfrentamiento {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "participante1_id")
    private Participante participante1;

    @ManyToOne
    @JoinColumn(name = "participante2_id")
    private Participante participante2;

    @ManyToOne
    @JoinColumn(name = "competencia_id")
    private Competencia competencia;

    private Integer puntosParticipante1;
    private Integer puntosParticipante2;
    private String resultado; // PENDIENTE, GANA_1, GANA_2, EMPATE
    private LocalDateTime fechaEnfrentamiento;
    private String ronda; // ELIMINATORIA, CUARTOS, SEMI, FINAL, ROUND_ROBIN, SUIZO_RONDA_X

    @ManyToOne
    @JoinColumn(name = "juez_id")
    private User juez; // Juez que registró el resultado

    // Constructor por defecto
    public Enfrentamiento() {
        this.resultado = "PENDIENTE";
        this.fechaEnfrentamiento = LocalDateTime.now();
    }
}