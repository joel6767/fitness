package com.fitness.app.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class EvaluacionRequest {
    @NotNull
    private Integer usuarioId;
    @NotNull
    private Integer deporteId;
    @NotNull
    private Integer objetivoId;
    @NotNull
    private List<RespuestaItem> respuestas;
}
