package com.ipn.burritolector.dto;

public record LibroDetalleResponse(Long id, String titulo, String autores, String editorial,
                                   String genero, String sinopsis, String imagenUrl,
                                   Integer miPuntuacion, Double promedio) {
}
