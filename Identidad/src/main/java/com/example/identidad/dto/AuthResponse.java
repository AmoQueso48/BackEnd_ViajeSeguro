package com.example.identidad.dto;

public record AuthResponse(String token, Long id, String nombreCompleto, String email, String rol) {
}
