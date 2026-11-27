package com.ipn.burritolector.controller;

import com.ipn.burritolector.dto.LibroDetalleResponse;
import com.ipn.burritolector.dto.LibroResponse;
import com.ipn.burritolector.dto.PuntuacionRequest;
import com.ipn.burritolector.model.Usuario;
import com.ipn.burritolector.service.CalificacionService;
import com.ipn.burritolector.service.LibroService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Galería y detalle de libros para lectores autenticados. */
@RestController
@RequestMapping("/api/libros")
@RequiredArgsConstructor
public class LibroController {

    private final LibroService libroService;
    private final CalificacionService calificacionService;

    @GetMapping
    public List<LibroResponse> galeria(@RequestParam(required = false) String q) {
        return libroService.listar(q);
    }

    @GetMapping("/{id}")
    public LibroDetalleResponse detalle(@PathVariable Long id, @AuthenticationPrincipal Usuario usuario) {
        return libroService.detalle(id, usuario);
    }

    @PutMapping("/{id}/puntuacion")
    public LibroDetalleResponse puntuar(@PathVariable Long id,
                                        @Valid @RequestBody PuntuacionRequest req,
                                        @AuthenticationPrincipal Usuario usuario) {
        return calificacionService.puntuar(id, usuario, req.puntuacion());
    }
}
