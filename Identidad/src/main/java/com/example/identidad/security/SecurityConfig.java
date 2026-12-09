package com.example.identidad.security;

import java.io.IOException;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import jakarta.servlet.http.HttpServletResponse;

/**
 * Reglas de acceso del microservicio. El CORS no se configura aqui: lo resuelve el gateway,
 * que es el unico punto de entrada del frontend.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final String AUTH = "/interno/identidad/auth";
    private static final String USUARIOS = "/interno/identidad/usuarios";

    private final JwtAuthFilter jwtAuthFilter;

    public SecurityConfig(JwtAuthFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }

    @Bean
    public SecurityFilterChain filtros(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(errores -> errores
                .authenticationEntryPoint((req, res, ex) -> responder(res, 401, "No autenticado"))
                .accessDeniedHandler((req, res, ex) -> responder(res, 403, "No tienes permiso para esta acción")))
            .authorizeHttpRequests(reglas -> reglas
                .requestMatchers(HttpMethod.POST, AUTH + "/login", AUTH + "/register").permitAll()
                .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                .requestMatchers(HttpMethod.GET, AUTH + "/conductores").hasRole("ADMIN")
                .requestMatchers(AUTH + "/me", AUTH + "/refresh").authenticated()
                .requestMatchers(USUARIOS, USUARIOS + "/**").hasRole("ADMIN")
                .anyRequest().denyAll())
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    private void responder(HttpServletResponse respuesta, int estado, String mensaje) throws IOException {
        respuesta.setStatus(estado);
        respuesta.setContentType("application/json;charset=UTF-8");
        respuesta.getWriter().write("{\"mensaje\":\"" + mensaje + "\"}");
    }
}
