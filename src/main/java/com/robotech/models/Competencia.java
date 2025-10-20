package com.robotech.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "competencias")
@Getter
@Setter
public class Competencia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;
    private String categoria;
    private String descripcion;
    private String reglas;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "torneo_id")
    private Torneo torneo;

    @OneToMany(mappedBy = "competencia", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Participante> participantes = new ArrayList<>();

    @OneToMany(mappedBy = "competencia", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Enfrentamiento> enfrentamientos = new ArrayList<>();

    public Competencia() {
    }

    public Competencia(String nombre, String categoria, String descripcion, Torneo torneo) {
        this.nombre = nombre;
        this.categoria = categoria;
        this.descripcion = descripcion;
        this.torneo = torneo;
    }
}