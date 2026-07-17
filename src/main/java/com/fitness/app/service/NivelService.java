package com.fitness.app.service;

import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Convierte las respuestas de la evaluacion inicial en un nivel
 * (principiante / intermedio / avanzado).
 *
 * Esta es una primera version basada en reglas simples: cada respuesta
 * numerica suma puntos segun rangos, y el total define el nivel.
 * Se puede ir afinando por deporte/objetivo conforme se cargue el catalogo real.
 */
@Service
public class NivelService {

    public String determinarNivel(List<String> valoresRespuestas) {
        int puntajeTotal = 0;

        for (String valor : valoresRespuestas) {
            puntajeTotal += puntuarRespuesta(valor);
        }

        double promedio = valoresRespuestas.isEmpty()
                ? 0
                : (double) puntajeTotal / valoresRespuestas.size();

        if (promedio < 1.5) return "principiante";
        if (promedio < 2.5) return "intermedio";
        return "avanzado";
    }

    /**
     * Intenta interpretar la respuesta como numero y la puntua en una escala 1-3.
     * Si no es numerica (ej. "si"/"no", una opcion de texto), se le da un puntaje neutro.
     */
    private int puntuarRespuesta(String valor) {
        try {
            double numero = Double.parseDouble(valor);
            if (numero <= 5) return 1;
            if (numero <= 15) return 2;
            return 3;
        } catch (NumberFormatException e) {
            return 2; // respuesta no numerica -> puntaje neutro
        }
    }
}
