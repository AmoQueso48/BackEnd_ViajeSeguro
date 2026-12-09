package com.example.gateway;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.route.RouteLocator;

@SpringBootTest
class GatewayRutasTest {

    @Autowired
    private RouteLocator routeLocator;

    @Test
    void exponeLasDiezMascaras() {
        List<String> ids = routeLocator.getRoutes()
                .map(Route::getId)
                .collectList()
                .block();

        assertThat(ids).containsExactlyInAnyOrder(
                "identidad-acceso", "identidad-personas", "flota-unidades",
                "flota-abastecimiento", "flota-revisiones", "operaciones-reservas",
                "operaciones-alertas", "reportes-analitica", "catalogo-tarifario",
                "catalogo-servicios");
    }

    @Test
    void noDependeDelMonolito() {
        List<String> ids = routeLocator.getRoutes()
                .map(Route::getId)
                .collectList()
                .block();

        assertThat(ids).doesNotContain("legado-monolito");
    }
}
