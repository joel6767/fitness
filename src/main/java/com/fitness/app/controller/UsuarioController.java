package com.fitness.app.controller;

import com.fitness.app.dto.UsuarioRegistroRequest;
import com.fitness.app.model.Usuario;
import com.fitness.app.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    @PostMapping("/registro")
    public Usuario registrar(@Valid @RequestBody UsuarioRegistroRequest request) {
        return usuarioService.registrar(request);
    }
}
