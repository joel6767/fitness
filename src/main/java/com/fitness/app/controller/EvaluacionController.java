package com.fitness.app.controller;

import com.fitness.app.dto.EvaluacionRequest;
import com.fitness.app.dto.RutinaResponse;
import com.fitness.app.service.RecomendacionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * Endpoint principal del flujo de negocio:
 * el usuario envia deporte + objetivo + respuestas de evaluacion,
 * y recibe la rutina generada por el motor de recomendacion.
 */
@RestController
@RequestMapping("/api/evaluacion")
@RequiredArgsConstructor
public class EvaluacionController {

    private final RecomendacionService recomendacionService;

    @PostMapping
    public RutinaResponse evaluarYGenerarRutina(@Valid @RequestBody EvaluacionRequest request) {
        return recomendacionService.generarRutina(request);
    }
}
