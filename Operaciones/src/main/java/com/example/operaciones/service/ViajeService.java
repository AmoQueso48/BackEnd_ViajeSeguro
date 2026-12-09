package com.example.operaciones.service;

import java.time.LocalDateTime;
import java.math.RoundingMode;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.operaciones.dto.AsignacionRequest;
import com.example.operaciones.dto.ViajeRequest;
import com.example.operaciones.model.Usuario;
import com.example.operaciones.model.Vehiculo;
import com.example.operaciones.model.Viaje;
import com.example.operaciones.repository.UsuarioRepository;
import com.example.operaciones.repository.VehiculoRepository;
import com.example.operaciones.repository.ViajeRepository;

@Service
@Transactional
public class ViajeService {

    private static final List<String> ESTADOS_ACTIVOS_CONDUCTOR = List.of("ASIGNADO", "EN_CURSO", "CON_RETRASO");

    private final ViajeRepository viajes;
    private final UsuarioRepository usuarios;
    private final VehiculoRepository vehiculos;

    public ViajeService(ViajeRepository viajes, UsuarioRepository usuarios, VehiculoRepository vehiculos) {
        this.viajes = viajes;
        this.usuarios = usuarios;
        this.vehiculos = vehiculos;
    }

    public List<Viaje> listarTodos() {
        return viajes.findAll();
    }

    public List<Viaje> listarPendientes() {
        return viajes.findByEstado("PENDIENTE");
    }

    public Viaje buscar(Long id) {
        return viajes.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Viaje no encontrado"));
    }

    public List<Viaje> listarPorUsuarioAutenticado(String email) {
        Usuario usuario = buscarUsuario(email);
        if ("CONDUCTOR".equalsIgnoreCase(usuario.getRol())) {
            return viajes.findByConductorId(usuario.getId());
        }
        if ("CLIENTE".equalsIgnoreCase(usuario.getRol())) {
            return viajes.findByClienteId(usuario.getId());
        }
        return viajes.findAll();
    }

    public Viaje crearViaje(ViajeRequest datos, String emailCliente) {
        if (!datos.getFechaHora().isAfter(LocalDateTime.now())
                || datos.getOrigen().trim().equalsIgnoreCase(datos.getDestino().trim())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La fecha debe ser futura y la ruta debe tener destinos distintos");
        }
        Usuario cliente = buscarUsuario(emailCliente);

        Viaje viaje = new Viaje();
        viaje.setOrigen(datos.getOrigen());
        viaje.setDestino(datos.getDestino());
        viaje.setCantidadPasajeros(datos.getCantidadPasajeros());
        viaje.setTipoServicio(datos.getTipoServicio());
        viaje.setFechaHora(datos.getFechaHora());
        aplicarTarifa(viaje, datos);
        viaje.setEstado("PENDIENTE");
        viaje.setCliente(cliente);
        return viajes.save(viaje);
    }

    public Viaje editarSolicitud(Long id, ViajeRequest datos) {
        Viaje viaje = viajes.buscarParaActualizar(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Viaje no encontrado"));
        if (!"PENDIENTE".equals(viaje.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Solo se edita una solicitud pendiente");
        }
        if (!datos.getFechaHora().isAfter(LocalDateTime.now())
                || datos.getOrigen().trim().equalsIgnoreCase(datos.getDestino().trim())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La fecha debe ser futura y la ruta debe tener destinos distintos");
        }
        viaje.setOrigen(datos.getOrigen());
        viaje.setDestino(datos.getDestino());
        viaje.setCantidadPasajeros(datos.getCantidadPasajeros());
        viaje.setTipoServicio(datos.getTipoServicio());
        viaje.setFechaHora(datos.getFechaHora());
        aplicarTarifa(viaje, datos);
        return viajes.save(viaje);
    }

    private void aplicarTarifa(Viaje viaje, ViajeRequest datos) {
        var costo = viajes.calcularCosto(datos.getTipoServicio(), datos.getKmEstimados())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "El servicio no existe o no esta activo"));
        viaje.setKmEstimados(datos.getKmEstimados());
        viaje.setCostoTotal(costo.setScale(2, RoundingMode.HALF_UP));
    }

    public Viaje asignarVehiculoYConductor(Long viajeId, AsignacionRequest datos) {
        Viaje viaje = viajes.buscarParaActualizar(viajeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Viaje no encontrado"));
        Vehiculo vehiculo = vehiculos.buscarParaActualizar(datos.getVehiculoId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vehiculo no encontrado"));
        Usuario conductor = usuarios.findById(datos.getConductorId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Conductor no encontrado"));

        boolean conductorOcupado = viajes.findByConductorId(conductor.getId()).stream()
                .anyMatch(v -> ESTADOS_ACTIVOS_CONDUCTOR.contains(v.getEstado()));

        if (!"PENDIENTE".equals(viaje.getEstado())
                || !"DISPONIBLE".equals(vehiculo.getEstado())
                || "VENCIDO".equals(vehiculo.getAlertaMantenimiento())
                || !"CONDUCTOR".equals(conductor.getRol())
                || vehiculo.getCapacidad() < viaje.getCantidadPasajeros()
                || conductorOcupado) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Recursos no disponibles o capacidad insuficiente");
        }

        viaje.setVehiculo(vehiculo);
        viaje.setConductor(conductor);
        viaje.setEstado("ASIGNADO");

        vehiculo.setEstado("EN_RUTA");
        vehiculos.save(vehiculo);

        return viajes.save(viaje);
    }

    public Viaje actualizarEstado(Long viajeId, String nuevoEstado, String email) {
        Viaje viaje = viajes.buscarParaActualizar(viajeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Viaje no encontrado"));
        Usuario actor = buscarUsuario(email);
        if (!"ADMIN".equals(actor.getRol())
                && (viaje.getConductor() == null || !viaje.getConductor().getId().equals(actor.getId()))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Viaje ajeno");
        }
        String actual = viaje.getEstado();
        boolean transicionValida = ("ASIGNADO".equals(actual) && "EN_CURSO".equals(nuevoEstado))
                || (List.of("EN_CURSO", "CON_RETRASO").contains(actual)
                    && List.of("EN_CURSO", "CON_RETRASO", "FINALIZADO").contains(nuevoEstado));
        if (!transicionValida) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cambio de estado invalido");
        }
        viaje.setEstado(nuevoEstado);
        if ("FINALIZADO".equals(nuevoEstado) && viaje.getVehiculo() != null) {
            viaje.getVehiculo().setEstado("DISPONIBLE");
            vehiculos.save(viaje.getVehiculo());
        }
        return viajes.save(viaje);
    }

    public Viaje calificarViaje(Long viajeId, Integer calificacion, String email) {
        Viaje viaje = viajes.buscarParaActualizar(viajeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Viaje no encontrado"));
        if (!viaje.getCliente().getEmail().equals(email)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Viaje ajeno");
        }
        if (!"FINALIZADO".equals(viaje.getEstado()) || viaje.getCalificacion() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Viaje no calificable");
        }
        viaje.setCalificacion(calificacion);
        return viajes.save(viaje);
    }

    public Viaje cancelarViaje(Long id, String email) {
        Viaje viaje = viajes.buscarParaActualizar(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Viaje no encontrado"));
        Usuario actor = buscarUsuario(email);
        boolean esDueno = viaje.getCliente().getId().equals(actor.getId());
        boolean esAdmin = "ADMIN".equals(actor.getRol());
        if (!esDueno && !esAdmin) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Viaje ajeno");
        }
        if (!List.of("PENDIENTE", "ASIGNADO").contains(viaje.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Solo se cancela un viaje pendiente o asignado");
        }
        if ("ASIGNADO".equals(viaje.getEstado()) && viaje.getVehiculo() != null) {
            Vehiculo vehiculo = vehiculos.buscarParaActualizar(viaje.getVehiculo().getId()).orElse(null);
            if (vehiculo != null) {
                vehiculo.setEstado("DISPONIBLE");
                vehiculos.save(vehiculo);
            }
        }
        viaje.setEstado("CANCELADO");
        return viajes.save(viaje);
    }

    public void eliminarViaje(Long viajeId) {
        Viaje viaje = viajes.buscarParaActualizar(viajeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Viaje no encontrado"));
        if (!"PENDIENTE".equals(viaje.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Solo se eliminan solicitudes pendientes");
        }
        viajes.delete(viaje);
    }

    private Usuario buscarUsuario(String email) {
        return usuarios.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }
}
