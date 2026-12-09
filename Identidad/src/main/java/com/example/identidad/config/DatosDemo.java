package com.example.identidad.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.example.identidad.model.Roles;
import com.example.identidad.model.Usuario;
import com.example.identidad.repository.UsuarioRepository;

/**
 * Crea usuarios de demostracion solo si la tabla esta vacia (por ejemplo, en una base nueva).
 * La clave sale de la variable DEMO_PASSWORD (por defecto 123456, solo para uso local).
 */
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DatosDemo implements CommandLineRunner {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder codificador;
    private final String claveDemo;

    public DatosDemo(UsuarioRepository usuarios, PasswordEncoder codificador,
                     @Value("${app.seed.demo-password}") String claveDemo) {
        this.usuarios = usuarios;
        this.codificador = codificador;
        this.claveDemo = claveDemo;
    }

    @Override
    public void run(String... args) {
        if (usuarios.count() > 0) {
            return;
        }
        crear("Colegio San Andrés", "mosquito@gmail.com", Roles.CLIENTE);
        crear("Carlos Pérez", "conductor@gmail.com", Roles.CONDUCTOR);
        crear("María González", "conductor2@gmail.com", Roles.CONDUCTOR);
        crear("Administrador Flota", "admin@gmail.com", Roles.ADMIN);
    }

    private void crear(String nombre, String email, String rol) {
        usuarios.save(new Usuario(null, nombre, email, codificador.encode(claveDemo), rol));
    }
}
