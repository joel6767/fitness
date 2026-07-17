package com.fitness.app.service;

import com.fitness.app.dto.PerfilFisicoRequest;
import com.fitness.app.model.PerfilFisico;
import com.fitness.app.model.Usuario;
import com.fitness.app.repository.PerfilFisicoRepository;
import com.fitness.app.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class PerfilFisicoService {

    private final PerfilFisicoRepository perfilFisicoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ImcService imcService;

    public PerfilFisico registrar(PerfilFisicoRequest request) {
        Usuario usuario = usuarioRepository.findById(request.getUsuarioId())
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        BigDecimal imc = imcService.calcularImc(request.getPesoKg(), request.getAlturaCm());
        String categoria = imcService.categorizarImc(imc);

        PerfilFisico perfil = new PerfilFisico();
        perfil.setUsuario(usuario);
        perfil.setPesoKg(request.getPesoKg());
        perfil.setAlturaCm(request.getAlturaCm());
        perfil.setEdad(request.getEdad());
        perfil.setSexo(request.getSexo());
        perfil.setImc(imc);
        perfil.setCategoriaImc(categoria);

        return perfilFisicoRepository.save(perfil);
    }
}
