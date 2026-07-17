package com.fitness.app.controller;

import com.fitness.app.model.Deporte;
import com.fitness.app.model.ObjetivoDeporte;
import com.fitness.app.repository.DeporteRepository;
import com.fitness.app.repository.ObjetivoDeporteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Endpoints de catalogo: listar deportes y los objetivos disponibles
 * para cada deporte (ej. Boxeo -> velocidad de manos, juego de pies...).
 */
@RestController
@RequestMapping("/api/catalogo")
@RequiredArgsConstructor
public class CatalogoController {

    private final DeporteRepository deporteRepository;
    private final ObjetivoDeporteRepository objetivoDeporteRepository;

    @GetMapping("/deportes")
    public List<Deporte> listarDeportes() {
        return deporteRepository.findAll();
    }

    @GetMapping("/deportes/{deporteId}/objetivos")
    public List<ObjetivoDeporte> listarObjetivosPorDeporte(@PathVariable Integer deporteId) {
        return objetivoDeporteRepository.findByDeporteId(deporteId);
    }
}
