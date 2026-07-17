package com.fitness.app.controller;

import com.fitness.app.dto.PerfilFisicoRequest;
import com.fitness.app.model.PerfilFisico;
import com.fitness.app.service.PerfilFisicoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/perfil-fisico")
@RequiredArgsConstructor
public class PerfilFisicoController {

    private final PerfilFisicoService perfilFisicoService;

    @PostMapping
    public PerfilFisico registrar(@Valid @RequestBody PerfilFisicoRequest request) {
        return perfilFisicoService.registrar(request);
    }
}
