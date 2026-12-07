package com.example.catalogo.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.catalogo.dto.TipoServicioRequest;
import com.example.catalogo.model.TipoServicio;
import com.example.catalogo.repository.TipoServicioRepository;

@Service
@Transactional
public class TipoServicioService {

    private final TipoServicioRepository tipos;

    public TipoServicioService(TipoServicioRepository tipos) {
        this.tipos = tipos;
    }

    public List<TipoServicio> listar() {
        return tipos.findAll();
    }

    public TipoServicio buscar(Long id) {
        return tipos.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tipo de servicio no encontrado"));
    }

    public TipoServicio crear(TipoServicioRequest datos) {
        if (tipos.existsByCodigo(datos.getCodigo())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un tipo de servicio con ese codigo");
        }
        TipoServicio t = new TipoServicio();
        aplicar(t, datos);
        return tipos.save(t);
    }

    public TipoServicio actualizar(Long id, TipoServicioRequest datos) {
        TipoServicio t = tipos.buscarParaActualizar(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tipo de servicio no encontrado"));
        if (!t.getCodigo().equals(datos.getCodigo()) && tipos.existsByCodigo(datos.getCodigo())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un tipo de servicio con ese codigo");
        }
        aplicar(t, datos);
        return tipos.save(t);
    }

    public void eliminar(Long id) {
        TipoServicio t = tipos.buscarParaActualizar(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tipo de servicio no encontrado"));
        tipos.delete(t);
    }

    private void aplicar(TipoServicio t, TipoServicioRequest datos) {
        t.setCodigo(datos.getCodigo().toUpperCase());
        t.setNombre(datos.getNombre());
        t.setDescripcion(datos.getDescripcion());
        t.setPrecioBase(datos.getPrecioBase());
        t.setPrecioPorKm(datos.getPrecioPorKm());
        t.setActivo(datos.getActivo());
    }
}
