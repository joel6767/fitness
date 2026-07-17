package com.fitness.app.service;

import com.fitness.app.dto.*;
import com.fitness.app.model.*;
import com.fitness.app.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * MOTOR DE RECOMENDACION
 * -----------------------
 * Recibe: usuario, deporte elegido, objetivo elegido y las respuestas
 * de la evaluacion inicial.
 *
 * Hace:
 *  1. Toma el ultimo perfil fisico del usuario (para su categoria de IMC).
 *  2. Calcula el nivel actual del usuario a partir de sus respuestas.
 *  3. Guarda la Evaluacion y sus RespuestaEvaluacion.
 *  4. Filtra el catalogo de Ejercicio por objetivo + nivel.
 *  5. Arma una Rutina con esos ejercicios organizados en bloques
 *     (calentamiento -> principal -> enfriamiento).
 */
@Service
@RequiredArgsConstructor
public class RecomendacionService {

    private final PerfilFisicoRepository perfilFisicoRepository;
    private final UsuarioRepository usuarioRepository;
    private final DeporteRepository deporteRepository;
    private final ObjetivoDeporteRepository objetivoDeporteRepository;
    private final PreguntaEvaluacionRepository preguntaEvaluacionRepository;
    private final EvaluacionRepository evaluacionRepository;
    private final RespuestaEvaluacionRepository respuestaEvaluacionRepository;
    private final EjercicioRepository ejercicioRepository;
    private final RutinaRepository rutinaRepository;
    private final RutinaEjercicioRepository rutinaEjercicioRepository;

    private final NivelService nivelService;

    @Transactional
    public RutinaResponse generarRutina(EvaluacionRequest request) {

        Usuario usuario = usuarioRepository.findById(request.getUsuarioId())
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        Deporte deporte = deporteRepository.findById(request.getDeporteId())
                .orElseThrow(() -> new IllegalArgumentException("Deporte no encontrado"));

        ObjetivoDeporte objetivo = objetivoDeporteRepository.findById(request.getObjetivoId())
                .orElseThrow(() -> new IllegalArgumentException("Objetivo no encontrado"));

        // 1. Categoria de IMC mas reciente del usuario (si no tiene, se usa "normal" por defecto)
        String categoriaImc = perfilFisicoRepository
                .findFirstByUsuarioIdOrderByFechaRegistroDesc(usuario.getId())
                .map(PerfilFisico::getCategoriaImc)
                .orElse("normal");

        // 2. Nivel segun las respuestas de la evaluacion
        List<String> valores = request.getRespuestas().stream()
                .map(RespuestaItem::getValor)
                .collect(Collectors.toList());
        String nivel = nivelService.determinarNivel(valores);

        // 3. Guardar la evaluacion
        Evaluacion evaluacion = new Evaluacion();
        evaluacion.setUsuario(usuario);
        evaluacion.setDeporte(deporte);
        evaluacion.setObjetivo(objetivo);
        evaluacion.setNivelResultante(nivel);
        evaluacion = evaluacionRepository.save(evaluacion);

        for (RespuestaItem item : request.getRespuestas()) {
            PreguntaEvaluacion pregunta = preguntaEvaluacionRepository.findById(item.getPreguntaId())
                    .orElseThrow(() -> new IllegalArgumentException("Pregunta no encontrada: " + item.getPreguntaId()));

            RespuestaEvaluacion respuesta = new RespuestaEvaluacion();
            respuesta.setEvaluacion(evaluacion);
            respuesta.setPregunta(pregunta);
            respuesta.setValor(item.getValor());
            respuestaEvaluacionRepository.save(respuesta);
        }

        // 4. Filtrar ejercicios por objetivo + nivel
        List<Ejercicio> ejerciciosFiltrados =
                ejercicioRepository.findByObjetivoIdAndNivelDificultad(objetivo.getId(), nivel);

        if (ejerciciosFiltrados.isEmpty()) {
            throw new IllegalStateException(
                    "Aun no hay ejercicios cargados para este objetivo y nivel. " +
                    "Completa el catalogo de ejercicios primero."
            );
        }

        // 5. Armar la rutina, ordenando por bloque: calentamiento -> principal -> enfriamiento
        Rutina rutina = new Rutina();
        rutina.setEvaluacion(evaluacion);
        rutina = rutinaRepository.save(rutina);

        List<Ejercicio> ordenados = ejerciciosFiltrados.stream()
                .sorted((a, b) -> ordenBloque(a.getTipoBloque()) - ordenBloque(b.getTipoBloque()))
                .collect(Collectors.toList());

        int orden = 1;
        for (Ejercicio ejercicio : ordenados) {
            RutinaEjercicio re = new RutinaEjercicio();
            re.setRutina(rutina);
            re.setEjercicio(ejercicio);
            re.setSeries(seriesSugeridas(nivel));
            re.setRepeticiones(repeticionesSugeridas(nivel));
            re.setDescansoSegundos(descansoSugerido(nivel));
            re.setOrden(orden++);
            rutinaEjercicioRepository.save(re);
        }

        // Construir la respuesta
        List<EjercicioRutinaResponse> ejerciciosResponse = ordenados.stream()
                .map(e -> new EjercicioRutinaResponse(
                        e.getNombre(),
                        e.getTipoBloque(),
                        seriesSugeridas(nivel),
                        repeticionesSugeridas(nivel),
                        descansoSugerido(nivel),
                        ordenados.indexOf(e) + 1
                ))
                .collect(Collectors.toList());

        return new RutinaResponse(rutina.getId(), nivel, categoriaImc, ejerciciosResponse);
    }

    private int ordenBloque(String tipoBloque) {
        return switch (tipoBloque) {
            case "calentamiento" -> 1;
            case "principal" -> 2;
            case "enfriamiento" -> 3;
            default -> 4;
        };
    }

    private int seriesSugeridas(String nivel) {
        return switch (nivel) {
            case "principiante" -> 2;
            case "intermedio" -> 3;
            default -> 4;
        };
    }

    private int repeticionesSugeridas(String nivel) {
        return switch (nivel) {
            case "principiante" -> 10;
            case "intermedio" -> 12;
            default -> 15;
        };
    }

    private int descansoSugerido(String nivel) {
        return switch (nivel) {
            case "principiante" -> 60;
            case "intermedio" -> 45;
            default -> 30;
        };
    }
}
