package com.ipn.burritolector.dto;

public record LibroResponse(Long id, String titulo, String autores, String editorial,
                            String genero, String sinopsis, String imagenUrl) {
}
