package com.example.identidad.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.identidad.dto.AuthResponse;
import com.example.identidad.dto.LoginRequest;
import com.example.identidad.dto.RegistroRequest;
import com.example.identidad.dto.UsuarioRespuesta;
import com.example.identidad.service.AuthService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/** Ruta interna. El frontend la ve a traves del gateway como /api/v1/acceso/... */
@RestController
@RequestMapping("/interno/identidad/auth")
@Tag(name = "Acceso", description = "Registro, inicio de sesión con JWT, sesión actual y renovación de token")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar un cliente (público)")
    public AuthResponse registrar(@Valid @RequestBody RegistroRequest datos) {
        return authService.registrar(datos);
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión y obtener un token JWT")
    public AuthResponse login(@Valid @RequestBody LoginRequest datos) {
        return authService.login(datos);
    }

    @GetMapping("/me")
    @Operation(summary = "Datos del usuario de la sesión actual")
    public UsuarioRespuesta sesion(Authentication autenticacion) {
        return authService.sesion(autenticacion.getName());
    }

    @PostMapping("/refresh")
    @Operation(summary = "Renovar el token mientras el actual siga vigente")
    public AuthResponse renovar(Authentication autenticacion) {
        return authService.renovar(autenticacion.getName());
    }

    @GetMapping("/conductores")
    @Operation(summary = "Listar los usuarios con rol CONDUCTOR (solo ADMIN)")
    public List<UsuarioRespuesta> conductores() {
        return authService.conductores();
    }
}
