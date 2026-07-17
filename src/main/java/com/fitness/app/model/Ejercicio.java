package com.fitness.app.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "ejercicio")
@Getter
@Setter
@NoArgsConstructor
public class Ejercicio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "objetivo_id", nullable = false)
    private ObjetivoDeporte objetivo;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "nivel_dificultad", nullable = false, length = 20)
    private String nivelDificultad; // principiante | intermedio | avanzado

    @Column(name = "tipo_bloque", nullable = false, length = 20)
    private String tipoBloque; // calentamiento | principal | enfriamiento
}
