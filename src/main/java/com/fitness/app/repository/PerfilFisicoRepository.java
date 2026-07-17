package com.fitness.app.repository;

import com.fitness.app.model.PerfilFisico;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PerfilFisicoRepository extends JpaRepository<PerfilFisico, Integer> {
    Optional<PerfilFisico> findFirstByUsuarioIdOrderByFechaRegistroDesc(Integer usuarioId);
    List<PerfilFisico> findByUsuarioIdOrderByFechaRegistroDesc(Integer usuarioId);
}
