package com.example.identidad.service;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.identidad.dto.UsuarioRequest;
import com.example.identidad.dto.UsuarioRespuesta;
import com.example.identidad.model.Usuario;
import com.example.identidad.repository.UsuarioRepository;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder codificador;

    public UsuarioService(UsuarioRepository usuarios, PasswordEncoder codificador) {
        this.usuarios = usuarios;
        this.codificador = codificador;
    }

    public List<UsuarioRespuesta> listar() {
        return usuarios.findAll().stream().map(UsuarioRespuesta::de).toList();
    }

    public UsuarioRespuesta buscar(Long id) {
        return UsuarioRespuesta.de(obtener(id));
    }

    @Transactional
    public UsuarioRespuesta crear(UsuarioRequest datos) {
        if (datos.password() == null || datos.password().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña es obligatoria");
        }
        String email = datos.email().trim();
        if (usuarios.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El email ya está registrado");
        }
        Usuario nuevo = new Usuario(null, datos.nombreCompleto().trim(), email,
                codificador.encode(datos.password()), datos.rol());
        return UsuarioRespuesta.de(usuarios.save(nuevo));
    }

    @Transactional
    public UsuarioRespuesta editar(Long id, UsuarioRequest datos, String emailQuienEdita) {
        Usuario usuario = obtener(id);
        String email = datos.email().trim();

        if (usuarios.existsByEmailAndIdNot(email, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El email ya está registrado");
        }
        boolean editaSuPropiaCuenta = usuario.getEmail().equals(emailQuienEdita);
        if (editaSuPropiaCuenta && !usuario.getRol().equals(datos.rol())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No puedes cambiar tu propio rol");
        }

        usuario.setNombreCompleto(datos.nombreCompleto().trim());
        usuario.setEmail(email);
        usuario.setRol(datos.rol());
        if (datos.password() != null && !datos.password().isBlank()) {
            usuario.setPassword(codificador.encode(datos.password()));
        }
        return UsuarioRespuesta.de(usuarios.save(usuario));
    }

    @Transactional
    public void eliminar(Long id, String emailQuienElimina) {
        Usuario usuario = obtener(id);

        if (usuario.getEmail().equals(emailQuienElimina)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No puedes eliminar tu propia cuenta");
        }
        try {
            usuarios.delete(usuario);
            usuarios.flush();
        } catch (DataIntegrityViolationException e) {
            // La base de datos impide borrar usuarios que tienen viajes asociados
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede eliminar: el usuario tiene viajes asociados");
        }
    }

    private Usuario obtener(Long id) {
        return usuarios.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }
}
