package com.ipn.burritolector.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "libros")
@Getter @Setter @NoArgsConstructor
public class Libro {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String titulo;

    @Column(nullable = false, length = 300)
    private String autores;

    @Column(nullable = false, length = 150)
    private String editorial;

    @Column(nullable = false, length = 100)
    private String genero;

    @Column(nullable = false, length = 4000)
    private String sinopsis;

    /** Nombre del archivo guardado en disco (null si no tiene imagen). */
    @Column(length = 100)
    private String imagen;
}
