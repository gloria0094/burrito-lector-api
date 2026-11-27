package com.ipn.burritolector.controller;

import com.ipn.burritolector.dto.AfinidadFila;
import com.ipn.burritolector.model.Usuario;
import com.ipn.burritolector.service.AfinidadService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/afinidad")
@RequiredArgsConstructor
public class AfinidadController {

    private final AfinidadService afinidadService;

    @GetMapping
    public List<AfinidadFila> afinidad(@AuthenticationPrincipal Usuario usuario) {
        return afinidadService.calcular(usuario);
    }
}
