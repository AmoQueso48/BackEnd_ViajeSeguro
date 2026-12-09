package com.example.identidad.dto;

import com.example.identidad.model.Usuario;

/** Usuario hacia afuera: nunca incluye la contraseña. */
public record UsuarioRespuesta(Long id, String nombreCompleto, String email, String rol) {

    public static UsuarioRespuesta de(Usuario usuario) {
        return new UsuarioRespuesta(usuario.getId(), usuario.getNombreCompleto(), usuario.getEmail(), usuario.getRol());
    }
}
