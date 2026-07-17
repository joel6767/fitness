package com.fitness.app.repository;

import com.fitness.app.model.ObjetivoDeporte;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ObjetivoDeporteRepository extends JpaRepository<ObjetivoDeporte, Integer> {
    List<ObjetivoDeporte> findByDeporteId(Integer deporteId);
}
