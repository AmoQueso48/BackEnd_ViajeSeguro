package com.example.com.transporte.config;

import com.example.com.transporte.model.Usuario;
import com.example.com.transporte.model.Vehiculo;
import com.example.com.transporte.model.Viaje;
import com.example.com.transporte.repository.UsuarioRepository;
import com.example.com.transporte.repository.VehiculoRepository;
import com.example.com.transporte.repository.ViajeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final VehiculoRepository vehiculoRepository;
    private final ViajeRepository viajeRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.ec2:false}")
    private boolean ec2;

    @Value("${app.demo.password-cliente:123456}")
    private String passwordCliente;

    @Value("${app.demo.password-conductor:123456}")
    private String passwordConductor;

    @Value("${app.demo.password-conductor2:123456}")
    private String passwordConductor2;

    @Value("${app.demo.password-admin:123456}")
    private String passwordAdmin;

    @Override
    public void run(String... args) {
        if (ec2) {
            var claves = java.util.List.of(passwordCliente, passwordConductor, passwordConductor2, passwordAdmin);
            if (claves.stream().anyMatch(clave -> clave.isBlank() || clave.length() < 12)
                    || new java.util.HashSet<>(claves).size() != claves.size()) {
                throw new IllegalStateException("EC2 requiere cuatro contraseñas distintas de al menos 12 caracteres.");
            }
        }
        if (usuarioRepository.count() == 0) {
            // Usuarios de testing
            Usuario cliente = usuarioRepository.save(new Usuario(null, "Colegio San Andrés", "mosquito@gmail.com", passwordEncoder.encode(passwordCliente), "CLIENTE"));
            Usuario conductor = usuarioRepository.save(new Usuario(null, "Carlos Pérez", "conductor@gmail.com", passwordEncoder.encode(passwordConductor), "CONDUCTOR"));
            usuarioRepository.save(new Usuario(null, "María González", "conductor2@gmail.com", passwordEncoder.encode(passwordConductor2), "CONDUCTOR"));
            usuarioRepository.save(new Usuario(null, "Administrador Flota", "admin@gmail.com", passwordEncoder.encode(passwordAdmin), "ADMIN"));

            // Vehiculos de testing
            Vehiculo bus1 = vehiculoRepository.save(new Vehiculo(null, "AB1234", "Mercedes BUS 400", 50, "EN_RUTA"));
            vehiculoRepository.save(new Vehiculo(null, "CD5678", "Volvo Paradiso 1800", 45, "DISPONIBLE"));
            vehiculoRepository.save(new Vehiculo(null, "EF9012", "Scania Marcopolo", 40, "FUERA_DE_SERVICIO"));

            // Viajes ya asignados a conductores de pruebita
            viajeRepository.save(new Viaje(null, "Las Condes", "Farellones", 35, "SR001",
                    LocalDateTime.now().plusDays(1), "ASIGNADO", null, cliente, conductor, bus1));

            viajeRepository.save(new Viaje(null, "Providencia", "Aeropuerto SCL", 20, "SR002",
                    LocalDateTime.now().plusDays(2), "PENDIENTE", null, cliente, null, null));
        }
    }
}
