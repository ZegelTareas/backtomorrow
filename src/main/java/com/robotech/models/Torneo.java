package com.robotech.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "torneos")
@Getter
@Setter

public class Torneo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;
    private String descripcion;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private String estado; // PLANIFICADO, ACTIVO, FINALIZADO
    private Integer maxParticipantes;
    private String categorias; // EJ: "FUTBOL, SUMO, LABERINTO"

    @OneToMany(mappedBy = "torneo", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Competencia> competencias = new ArrayList<>();

    
    public Torneo() {
    }

    public Torneo(String nombre, String descripcion, LocalDate fechaInicio, LocalDate fechaFin, 
                  String estado, Integer maxParticipantes, String categorias) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.estado = estado;
        this.maxParticipantes = maxParticipantes;
        this.categorias = categorias;
    }
}