package com.ipn.burritolector.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Datos del formulario (multipart/form-data) para crear o editar un libro. */
public record LibroForm(
        @NotBlank(message = "El título es obligatorio")
        @Size(max = 200, message = "El título no puede exceder 200 caracteres")
        String titulo,

        @NotBlank(message = "Los autores son obligatorios")
        @Size(max = 300, message = "Los autores no pueden exceder 300 caracteres")
        String autores,

        @NotBlank(message = "La editorial es obligatoria")
        @Size(max = 150, message = "La editorial no puede exceder 150 caracteres")
        String editorial,

        @NotBlank(message = "El género es obligatorio")
        @Size(max = 100, message = "El género no puede exceder 100 caracteres")
        String genero,

        @NotBlank(message = "La sinopsis es obligatoria")
        @Size(max = 4000, message = "La sinopsis no puede exceder 4000 caracteres")
        String sinopsis) {
}
