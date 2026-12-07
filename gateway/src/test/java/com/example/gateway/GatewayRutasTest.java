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
    void exponeLasRutasDeIdentidadYLaDeRespaldo() {
        List<String> ids = routeLocator.getRoutes()
                .map(Route::getId)
                .collectList()
                .block();

        assertThat(ids).containsExactlyInAnyOrder("identidad-acceso", "identidad-personas", "legado-monolito");
    }

    @Test
    void laRutaDeRespaldoEsLaUltima() {
        List<String> ids = routeLocator.getRoutes()
                .map(Route::getId)
                .collectList()
                .block();

        assertThat(ids).last().isEqualTo("legado-monolito");
    }
}
