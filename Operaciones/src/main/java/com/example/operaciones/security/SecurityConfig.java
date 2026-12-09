package com.example.operaciones.security;

import java.io.IOException;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import jakarta.servlet.http.HttpServletResponse;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final String VIAJES = "/interno/operaciones/viajes";
    private static final String NOVEDADES = "/interno/operaciones/novedades";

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
                .accessDeniedHandler((req, res, ex) -> responder(res, 403, "No tienes permiso para esta accion")))
            .authorizeHttpRequests(reglas -> reglas
                .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                .requestMatchers(HttpMethod.GET, VIAJES + "/mis-viajes").hasAnyRole("CLIENTE", "CONDUCTOR", "ADMIN")
                .requestMatchers(HttpMethod.POST, VIAJES).hasRole("CLIENTE")
                .requestMatchers(HttpMethod.PUT, VIAJES + "/*/calificar").hasRole("CLIENTE")
                .requestMatchers(HttpMethod.PUT, VIAJES + "/*/cancelar").hasAnyRole("CLIENTE", "ADMIN")
                .requestMatchers(HttpMethod.PUT, VIAJES + "/*/estado").hasAnyRole("ADMIN", "CONDUCTOR")
                .requestMatchers(VIAJES + "/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, NOVEDADES).hasRole("CONDUCTOR")
                .requestMatchers(NOVEDADES + "/**").hasRole("ADMIN")
                .anyRequest().denyAll())
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    private void responder(HttpServletResponse respuesta, int estado, String mensaje) throws IOException {
        respuesta.setStatus(estado);
        respuesta.setContentType("application/json;charset=UTF-8");
        respuesta.getWriter().write("{\"mensaje\":\"" + mensaje + "\"}");
    }
}
