package com.fitness.app.repository;

import com.fitness.app.model.Deporte;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeporteRepository extends JpaRepository<Deporte, Integer> {
}
