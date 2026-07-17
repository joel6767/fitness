package com.fitness.app.repository;

import com.fitness.app.model.Progreso;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProgresoRepository extends JpaRepository<Progreso, Integer> {
    List<Progreso> findByUsuarioIdOrderByFechaDesc(Integer usuarioId);
}
