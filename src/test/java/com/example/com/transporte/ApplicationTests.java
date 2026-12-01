package com.example.com.transporte;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:testviajes;DB_CLOSE_DELAY=-1", "spring.jpa.hibernate.ddl-auto=create-drop", "spring.datasource.driver-class-name=org.h2.Driver", "spring.datasource.username=sa", "spring.datasource.password="})
@AutoConfigureMockMvc
class ApplicationTests {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    private String token(String email, String rol) throws Exception {
        String body = mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
            .content(json.writeValueAsString(java.util.Map.of("email",email,"password","123456","rol",rol))))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return json.readTree(body).get("token").asText();
    }
    @Test void sinTokenRechazado() throws Exception {
        mvc.perform(get("/api/v1/vehiculos")).andExpect(status().isUnauthorized());
    }
    @Test void clienteNoAdmin() throws Exception {
        mvc.perform(get("/api/v1/vehiculos").header("Authorization","Bearer "+token("mosquito@gmail.com","CLIENTE"))).andExpect(status().isForbidden());
    }
    @Test void registroNoElevaRol() throws Exception {
        mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON)
            .content("{\"nombreCompleto\":\"Prueba\",\"email\":\"prueba-rol@example.test\",\"password\":\"123456\",\"rol\":\"ADMIN\"}"))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.rol").value("CLIENTE"));
    }
    @Test void usuarioNoExponePassword() throws Exception {
        mvc.perform(get("/api/v1/auth/me").header("Authorization","Bearer "+token("mosquito@gmail.com","CLIENTE")))
            .andExpect(status().isOk()).andExpect(jsonPath("$.password").doesNotExist());
    }
    @Test void crudVehiculo() throws Exception {
        String auth="Bearer "+token("admin@gmail.com","ADMIN");
        String data="{\"patente\":\"TEST01\",\"modelo\":\"Bus de prueba\",\"capacidad\":30,\"estado\":\"DISPONIBLE\"}";
        String respuesta=mvc.perform(post("/api/v1/vehiculos").header("Authorization",auth).contentType(MediaType.APPLICATION_JSON).content(data))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long id=json.readTree(respuesta).get("id").asLong();
        mvc.perform(get("/api/v1/vehiculos/"+id).header("Authorization",auth)).andExpect(status().isOk());
        mvc.perform(put("/api/v1/vehiculos/"+id).header("Authorization",auth).contentType(MediaType.APPLICATION_JSON).content(data.replace("30","35")))
            .andExpect(status().isOk()).andExpect(jsonPath("$.capacidad").value(35));
        mvc.perform(delete("/api/v1/vehiculos/"+id).header("Authorization",auth)).andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/vehiculos/"+id).header("Authorization",auth)).andExpect(status().isNotFound());
    }
    @Test void renovarToken() throws Exception {
        mvc.perform(post("/api/v1/auth/refresh").header("Authorization","Bearer "+token("admin@gmail.com","ADMIN")))
            .andExpect(status().isOk()).andExpect(jsonPath("$.token").exists());
    }
    @Test void fechaPasadaRechazada() throws Exception {
        String auth = "Bearer " + token("mosquito@gmail.com", "CLIENTE");
        String data = json.writeValueAsString(java.util.Map.of("origen", "Santiago", "destino", "Talca", "cantidadPasajeros", 20, "tipoServicio", "SR001", "fechaHora", java.time.LocalDateTime.now().minusDays(1).toString()));
        mvc.perform(post("/api/v1/viajes").header("Authorization", auth).contentType(MediaType.APPLICATION_JSON).content(data)).andExpect(status().isBadRequest());
    }
    @Test void cancelarSolicitudPropia() throws Exception {
        String auth = "Bearer " + token("mosquito@gmail.com", "CLIENTE");
        String data = json.writeValueAsString(java.util.Map.of("origen", "Santiago", "destino", "Talca", "cantidadPasajeros", 20, "tipoServicio", "SR001", "fechaHora", java.time.LocalDateTime.now().plusDays(2).toString()));
        String respuesta = mvc.perform(post("/api/v1/viajes").header("Authorization", auth).contentType(MediaType.APPLICATION_JSON).content(data)).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long id = json.readTree(respuesta).get("id").asLong();
        mvc.perform(put("/api/v1/viajes/" + id + "/cancelar").header("Authorization", auth)).andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("CANCELADO"));
    }
    @Test void mantenimientoYCombustible() throws Exception {
        String auth = "Bearer " + token("admin@gmail.com", "ADMIN");
        String datos = "{\"patente\":\"MANT01\",\"modelo\":\"Bus\",\"capacidad\":30,\"estado\":\"DISPONIBLE\",\"kilometraje\":10000,\"proximoMantenimiento\":10000}";
        String respuesta = mvc.perform(post("/api/v1/vehiculos").header("Authorization", auth).contentType(MediaType.APPLICATION_JSON).content(datos)).andExpect(status().isCreated()).andExpect(jsonPath("$.alertaMantenimiento").value("VENCIDO")).andReturn().getResponse().getContentAsString();
        long id = json.readTree(respuesta).get("id").asLong();
        String carga = json.writeValueAsString(java.util.Map.of("vehiculoId", id, "litros", 30, "costo", 30000));
        mvc.perform(post("/api/v1/vehiculos/combustible").header("Authorization", auth).contentType(MediaType.APPLICATION_JSON).content(carga)).andExpect(status().isCreated());
        mvc.perform(get("/api/v1/vehiculos/combustible").header("Authorization", auth)).andExpect(status().isOk());
        mvc.perform(delete("/api/v1/vehiculos/" + id).header("Authorization", auth)).andExpect(status().isConflict());
    }
}
