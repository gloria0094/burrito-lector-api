package com.ipn.burritolector.dto;

/** Una fila de la tabla de afinidad (libro en común con un lector muy afín). */
public record AfinidadFila(Long libroId, String titulo, Long lectorId, String lector,
                           int suRating, int miRating, double afinidad) {
}
