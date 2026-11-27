package com.ipn.burritolector.controller;

import com.ipn.burritolector.dto.AuthResponse;
import com.ipn.burritolector.dto.LoginRequest;
import com.ipn.burritolector.dto.RegistroRequest;
import com.ipn.burritolector.model.Rol;
import com.ipn.burritolector.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse registro(@Valid @RequestBody RegistroRequest req) {
        return authService.registrar(req);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) {
        return authService.login(req, Rol.LECTOR);
    }

    @PostMapping("/admin/login")
    public AuthResponse loginAdmin(@Valid @RequestBody LoginRequest req) {
        return authService.login(req, Rol.ADMIN);
    }
}
