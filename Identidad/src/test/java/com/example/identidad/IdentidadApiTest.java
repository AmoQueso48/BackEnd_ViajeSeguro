package com.example.identidad;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import com.example.identidad.model.Usuario;
import com.example.identidad.repository.UsuarioRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:identidad;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "jwt.secret=clave-solo-para-pruebas-1234567890-abcdefghij",
        "app.seed.enabled=false"
})
@AutoConfigureMockMvc
class IdentidadApiTest {

    private static final String AUTH = "/interno/identidad/auth";
    private static final String USUARIOS = "/interno/identidad/usuarios";
    private static final String CLAVE = "clave123";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UsuarioRepository usuarios;
    @Autowired
    private PasswordEncoder codificador;
    @Autowired
    private ObjectMapper json;

    @BeforeEach
    void prepararUsuarios() {
        usuarios.deleteAll();
        guardar("Admin Prueba", "admin@test.cl", "ADMIN");
        guardar("Cliente Prueba", "cliente@test.cl", "CLIENTE");
        guardar("Conductor Prueba", "conductor@test.cl", "CONDUCTOR");
    }


    @Test
    void loginCorrectoEntregaToken() throws Exception {
        mvc.perform(post(AUTH + "/login").contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo("email", "admin@test.cl", "password", CLAVE, "rol", "ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.rol").value("ADMIN"));
    }

    @Test
    void loginConClaveIncorrectaDevuelve401() throws Exception {
        mvc.perform(post(AUTH + "/login").contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo("email", "admin@test.cl", "password", "otra-clave")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje").value("Credenciales incorrectas"));
    }

    @Test
    void loginConRolQueNoCoincideDevuelve403() throws Exception {
        mvc.perform(post(AUTH + "/login").contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo("email", "cliente@test.cl", "password", CLAVE, "rol", "ADMIN")))
                .andExpect(status().isForbidden());
    }

    @Test
    void registroPublicoSiempreCreaUnCliente() throws Exception {
        mvc.perform(post(AUTH + "/register").contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo("nombreCompleto", "Ana Pérez", "email", "ana@test.cl",
                                "password", "secreto1", "rol", "ADMIN")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rol").value("CLIENTE"));
    }

    @Test
    void registroConEmailRepetidoDevuelve409() throws Exception {
        mvc.perform(post(AUTH + "/register").contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo("nombreCompleto", "Otro Cliente", "email", "cliente@test.cl",
                                "password", "secreto1")))
                .andExpect(status().isConflict());
    }

    @Test
    void registroConClaveCortaDevuelve400() throws Exception {
        mvc.perform(post(AUTH + "/register").contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo("nombreCompleto", "Ana Pérez", "email", "ana@test.cl", "password", "123")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").isNotEmpty());
    }

    @Test
    void meDevuelveLaSesionSinExponerLaClave() throws Exception {
        mvc.perform(get(AUTH + "/me").header("Authorization", "Bearer " + token("cliente@test.cl")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("cliente@test.cl"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void refreshEntregaUnTokenNuevo() throws Exception {
        mvc.perform(post(AUTH + "/refresh").header("Authorization", "Bearer " + token("cliente@test.cl")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }


    @Test
    void sinTokenElMantenedorDevuelve401() throws Exception {
        mvc.perform(get(USUARIOS)).andExpect(status().isUnauthorized());
    }

    @Test
    void unClienteNoPuedeUsarElMantenedor() throws Exception {
        mvc.perform(get(USUARIOS).header("Authorization", "Bearer " + token("cliente@test.cl")))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminHaceElCrudCompletoDeUsuarios() throws Exception {
        String bearer = "Bearer " + token("admin@test.cl");

        String creado = mvc.perform(post(USUARIOS).header("Authorization", bearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo("nombreCompleto", "Nuevo Conductor", "email", "nuevo@test.cl",
                                "password", "secreto1", "rol", "CONDUCTOR")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.password").doesNotExist())
                .andReturn().getResponse().getContentAsString();
        Number id = JsonPath.read(creado, "$.id");
        String ruta = USUARIOS + "/" + id.longValue();

        mvc.perform(get(ruta).header("Authorization", bearer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("nuevo@test.cl"));
        mvc.perform(get(USUARIOS).header("Authorization", bearer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4));

        mvc.perform(put(ruta).header("Authorization", bearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo("nombreCompleto", "Conductor Editado", "email", "nuevo@test.cl",
                                "rol", "CONDUCTOR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombreCompleto").value("Conductor Editado"));

        mvc.perform(delete(ruta).header("Authorization", bearer)).andExpect(status().isNoContent());
        mvc.perform(get(ruta).header("Authorization", bearer)).andExpect(status().isNotFound());
    }

    @Test
    void unAdminNoPuedeEliminarSuPropiaCuenta() throws Exception {
        Long idAdmin = usuarios.findByEmail("admin@test.cl").orElseThrow().getId();
        mvc.perform(delete(USUARIOS + "/" + idAdmin)
                        .header("Authorization", "Bearer " + token("admin@test.cl")))
                .andExpect(status().isConflict());
    }

    @Test
    void crearUsuarioConRolInvalidoDevuelve400() throws Exception {
        mvc.perform(post(USUARIOS).header("Authorization", "Bearer " + token("admin@test.cl"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo("nombreCompleto", "Raro", "email", "raro@test.cl",
                                "password", "secreto1", "rol", "SUPERHEROE")))
                .andExpect(status().isBadRequest());
    }

    private void guardar(String nombre, String email, String rol) {
        usuarios.save(new Usuario(null, nombre, email, codificador.encode(CLAVE), rol));
    }

    private String token(String email) throws Exception {
        String respuesta = mvc.perform(post(AUTH + "/login").contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo("email", email, "password", CLAVE)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(respuesta, "$.token");
    }

    private String cuerpo(String... paresClaveValor) throws Exception {
        Map<String, String> datos = new java.util.LinkedHashMap<>();
        for (int i = 0; i < paresClaveValor.length; i += 2) {
            datos.put(paresClaveValor[i], paresClaveValor[i + 1]);
        }
        return json.writeValueAsString(datos);
    }
}
