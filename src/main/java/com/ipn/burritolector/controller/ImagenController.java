package com.ipn.burritolector.controller;

import com.ipn.burritolector.service.AlmacenamientoService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

/** Sirve las portadas. Es público para poder usarlo directo en <img src="...">. */
@RestController
@RequestMapping("/api/imagenes")
@RequiredArgsConstructor
public class ImagenController {

    private final AlmacenamientoService almacenamiento;

    @GetMapping("/{nombre:.+}")
    public ResponseEntity<Resource> ver(@PathVariable String nombre) {
        Resource recurso = almacenamiento.cargar(nombre);
        return ResponseEntity.ok()
                .contentType(almacenamiento.tipo(nombre))
                .cacheControl(CacheControl.maxAge(Duration.ofDays(7)))
                .body(recurso);
    }
}
