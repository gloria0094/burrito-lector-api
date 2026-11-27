package com.ipn.burritolector.controller;

import com.ipn.burritolector.dto.LibroForm;
import com.ipn.burritolector.dto.LibroResponse;
import com.ipn.burritolector.service.LibroService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/** CRUD de libros (solo ADMIN). Crear y editar reciben multipart/form-data. */
@RestController
@RequestMapping("/api/admin/libros")
@RequiredArgsConstructor
public class AdminLibroController {

    private final LibroService libroService;

    @GetMapping
    public List<LibroResponse> listar(@RequestParam(required = false) String q) {
        return libroService.listar(q);
    }

    @GetMapping("/{id}")
    public LibroResponse obtener(@PathVariable Long id) {
        return libroService.obtener(id);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public LibroResponse crear(@Valid @ModelAttribute LibroForm form,
                               @RequestParam(value = "imagen", required = false) MultipartFile imagen) {
        return libroService.crear(form, imagen);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public LibroResponse actualizar(@PathVariable Long id,
                                    @Valid @ModelAttribute LibroForm form,
                                    @RequestParam(value = "imagen", required = false) MultipartFile imagen) {
        return libroService.actualizar(id, form, imagen);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        libroService.eliminar(id);
    }
}
