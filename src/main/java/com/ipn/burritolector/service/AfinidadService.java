package com.ipn.burritolector.service;

import com.ipn.burritolector.dto.AfinidadFila;
import com.ipn.burritolector.model.Calificacion;
import com.ipn.burritolector.model.Usuario;
import com.ipn.burritolector.repository.CalificacionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Afinidad entre lectores basada en la diferencia promedio de puntuaciones
 * sobre los libros que ambos calificaron.
 *
 *   afinidad = 1 - (promedio de |miRating - suRating| / 4)      // rango 0..1
 *
 * (4 es la mayor diferencia posible en una escala de 1 a 5).
 * Solo se muestran lectores con al menos N libros en común y afinidad >= umbral.
 */
@Service
public class AfinidadService {

    private final CalificacionRepository calificaciones;
    private final int minimoComunes;
    private final double umbral;

    public AfinidadService(CalificacionRepository calificaciones,
                           @Value("${app.afinidad.minimo-comunes}") int minimoComunes,
                           @Value("${app.afinidad.umbral}") double umbral) {
        this.calificaciones = calificaciones;
        this.minimoComunes = minimoComunes;
        this.umbral = umbral;
    }

    @Transactional(readOnly = true)
    public List<AfinidadFila> calcular(Usuario yo) {
        List<Calificacion> mias = calificaciones.findDeUsuario(yo.getId());
        if (mias.isEmpty()) return List.of();

        Map<Long, Integer> misPuntos = mias.stream()
                .collect(Collectors.toMap(c -> c.getLibro().getId(), Calificacion::getPuntuacion));

        List<Calificacion> deOtros = calificaciones
                .findDeOtrosEnLibros(new ArrayList<>(misPuntos.keySet()), yo.getId());

        Map<Long, List<Calificacion>> porLector = deOtros.stream()
                .collect(Collectors.groupingBy(c -> c.getUsuario().getId()));

        List<AfinidadFila> filas = new ArrayList<>();
        for (List<Calificacion> comunes : porLector.values()) {
            if (comunes.size() < minimoComunes) continue;

            double difPromedio = comunes.stream()
                    .mapToInt(c -> Math.abs(misPuntos.get(c.getLibro().getId()) - c.getPuntuacion()))
                    .average().orElse(4);
            double afinidad = 1 - difPromedio / 4.0;
            if (afinidad < umbral) continue;

            double pct = Math.round(afinidad * 1000) / 10.0;
            for (Calificacion c : comunes) {
                filas.add(new AfinidadFila(
                        c.getLibro().getId(), c.getLibro().getTitulo(),
                        c.getUsuario().getId(), c.getUsuario().getNombreCompleto(),
                        c.getPuntuacion(), misPuntos.get(c.getLibro().getId()), pct));
            }
        }
        filas.sort(Comparator.comparingDouble(AfinidadFila::afinidad).reversed()
                .thenComparing(AfinidadFila::lector)
                .thenComparing(AfinidadFila::titulo));
        return filas;
    }
}
