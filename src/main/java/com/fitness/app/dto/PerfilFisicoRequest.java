package com.fitness.app.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class PerfilFisicoRequest {
    @NotNull
    private Integer usuarioId;
    @NotNull
    private BigDecimal pesoKg;
    @NotNull
    private BigDecimal alturaCm;
    @NotNull
    private Integer edad;
    @NotNull
    private String sexo;
}
