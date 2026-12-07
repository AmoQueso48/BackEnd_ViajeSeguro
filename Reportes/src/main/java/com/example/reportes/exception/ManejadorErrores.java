package com.example.reportes.exception;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class ManejadorErrores {

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> errorDeNegocio(ResponseStatusException e) {
        String mensaje = e.getReason() != null ? e.getReason() : "Solicitud rechazada";
        return ResponseEntity.status(e.getStatusCode()).body(Map.of("mensaje", mensaje));
    }
}
