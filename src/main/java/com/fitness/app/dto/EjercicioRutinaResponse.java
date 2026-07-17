package com.fitness.app.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class EjercicioRutinaResponse {
    private String nombre;
    private String tipoBloque;
    private Integer series;
    private Integer repeticiones;
    private Integer descansoSegundos;
    private Integer orden;
}
