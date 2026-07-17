package com.fitness.app.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class RutinaResponse {
    private Integer rutinaId;
    private String nivelResultante;
    private String categoriaImc;
    private List<EjercicioRutinaResponse> ejercicios;
}
