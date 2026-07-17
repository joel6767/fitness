package com.fitness.app.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "pregunta_evaluacion")
@Getter
@Setter
@NoArgsConstructor
public class PreguntaEvaluacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "objetivo_id", nullable = false)
    private ObjetivoDeporte objetivo;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String texto;

    @Column(name = "tipo_respuesta", nullable = false, length = 20)
    private String tipoRespuesta; // numerico | opcion | tiempo
}
