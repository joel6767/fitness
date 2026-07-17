package com.fitness.app.repository;

import com.fitness.app.model.Ejercicio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EjercicioRepository extends JpaRepository<Ejercicio, Integer> {
    List<Ejercicio> findByObjetivoIdAndNivelDificultad(Integer objetivoId, String nivelDificultad);
}
