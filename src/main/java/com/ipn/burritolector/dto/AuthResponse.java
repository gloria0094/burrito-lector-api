package com.ipn.burritolector.dto;

public record AuthResponse(String token, String tipo, Long id, String nombreCompleto, String correo, String rol) {
}
