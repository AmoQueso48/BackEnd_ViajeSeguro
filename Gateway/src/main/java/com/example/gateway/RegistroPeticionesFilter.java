package com.example.gateway;

import java.net.URI;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.support.ServerWebExchangeUtils;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

@Component
public class RegistroPeticionesFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(RegistroPeticionesFilter.class);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String metodo = exchange.getRequest().getMethod().name();
        String alias = exchange.getRequest().getURI().getRawPath();

        return chain.filter(exchange)
                .doOnSuccess(vacio -> registrar(exchange, metodo, alias))
                .doOnError(error -> log.warn("{} {} -> no se pudo contactar al microservicio: {}",
                        metodo, alias, error.getMessage()));
    }

    private void registrar(ServerWebExchange exchange, String metodo, String alias) {
        Route ruta = exchange.getAttribute(ServerWebExchangeUtils.GATEWAY_ROUTE_ATTR);
        URI destino = exchange.getAttribute(ServerWebExchangeUtils.GATEWAY_REQUEST_URL_ATTR);
        HttpStatusCode estado = exchange.getResponse().getStatusCode();

        log.info("{} {} -> [{}] {} -> HTTP {}",
                metodo,
                alias,
                ruta != null ? ruta.getId() : "sin-ruta",
                destino,
                estado != null ? estado.value() : "?");
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}
