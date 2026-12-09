package com.example.identidad.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UsuarioRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
        String nombreCompleto,

        @NotBlank(message = "El email es obligatorio")
        @Pattern(regexp = "[^@\\s]+@[^@\\s]+\\.[^@\\s]+", message = "El email no es válido")
        String email,

        // Obligatoria al crear. Al editar se puede omitir para conservar la actual.
        @Size(min = 6, max = 72, message = "La contraseña debe tener entre 6 y 72 caracteres")
        String password,

        @NotBlank(message = "El rol es obligatorio")
        @Pattern(regexp = "ADMIN|CLIENTE|CONDUCTOR", message = "El rol debe ser ADMIN, CLIENTE o CONDUCTOR")
        String rol) {
}
