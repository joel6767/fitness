package com.fitness.app.repository;

import com.fitness.app.model.PreguntaEvaluacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PreguntaEvaluacionRepository extends JpaRepository<PreguntaEvaluacion, Integer> {
    List<PreguntaEvaluacion> findByObjetivoId(Integer objetivoId);
}
