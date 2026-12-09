package com.example.identidad.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.identidad.dto.AuthResponse;
import com.example.identidad.dto.LoginRequest;
import com.example.identidad.dto.RegistroRequest;
import com.example.identidad.dto.UsuarioRespuesta;
import com.example.identidad.model.Roles;
import com.example.identidad.model.Usuario;
import com.example.identidad.repository.UsuarioRepository;
import com.example.identidad.security.JwtService;

@Service
public class AuthService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder codificador;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarios, PasswordEncoder codificador, JwtService jwtService) {
        this.usuarios = usuarios;
        this.codificador = codificador;
        this.jwtService = jwtService;
    }

    /** Registro publico: el rol siempre es CLIENTE, sin importar lo que envie el cliente HTTP. */
    public AuthResponse registrar(RegistroRequest datos) {
        String email = datos.email().trim();
        if (usuarios.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El email ya está registrado");
        }
        Usuario nuevo = new Usuario(null, datos.nombreCompleto().trim(), email,
                codificador.encode(datos.password()), Roles.CLIENTE);
        return respuestaConToken(usuarios.save(nuevo));
    }

    public AuthResponse login(LoginRequest datos) {
        Usuario usuario = usuarios.findByEmail(datos.email().trim()).orElse(null);

        if (usuario == null || !codificador.matches(datos.password(), usuario.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales incorrectas");
        }

        boolean indicoRol = datos.rol() != null && !datos.rol().isBlank();
        if (indicoRol && !usuario.getRol().equalsIgnoreCase(datos.rol())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "El rol seleccionado no coincide con el usuario");
        }
        return respuestaConToken(usuario);
    }

    /** Datos del usuario dueño del token (sirve para recuperar la sesion al recargar la pagina). */
    public UsuarioRespuesta sesion(String email) {
        return UsuarioRespuesta.de(buscarPorEmail(email));
    }

    /** Entrega un token nuevo mientras el actual siga vigente. */
    public AuthResponse renovar(String email) {
        return respuestaConToken(buscarPorEmail(email));
    }

    public List<UsuarioRespuesta> conductores() {
        return usuarios.findByRol(Roles.CONDUCTOR).stream().map(UsuarioRespuesta::de).toList();
    }

    private Usuario buscarPorEmail(String email) {
        return usuarios.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sesión no válida"));
    }

    private AuthResponse respuestaConToken(Usuario usuario) {
        String token = jwtService.generarToken(usuario.getEmail(), usuario.getRol());
        return new AuthResponse(token, usuario.getId(), usuario.getNombreCompleto(), usuario.getEmail(), usuario.getRol());
    }
}
