package com.example.com.transporte.service;

import com.example.com.transporte.dto.AsignacionRequest;
import com.example.com.transporte.dto.ViajeRequest;
import com.example.com.transporte.model.Usuario;
import com.example.com.transporte.model.Vehiculo;
import com.example.com.transporte.model.Viaje;
import com.example.com.transporte.repository.UsuarioRepository;
import com.example.com.transporte.repository.VehiculoRepository;
import com.example.com.transporte.repository.ViajeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class ViajeService {

    private final ViajeRepository viajeRepository;
    private final UsuarioRepository usuarioRepository;
    private final VehiculoRepository vehiculoRepository;

    public List<Viaje> listarTodos() {
        return viajeRepository.findAll();
    }

    public List<Viaje> listarPendientes() {
        return viajeRepository.findByEstado("PENDIENTE");
    }

    public List<Viaje> listarPorUsuarioAutenticado(String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if ("CONDUCTOR".equalsIgnoreCase(usuario.getRol())) {
            return viajeRepository.findByConductorId(usuario.getId());
        } else if ("CLIENTE".equalsIgnoreCase(usuario.getRol())) {
            return viajeRepository.findByClienteId(usuario.getId());
        }
        return viajeRepository.findAll();
    }

    public Viaje crearViaje(ViajeRequest request, String emailCliente) {
        if (request.getOrigen() == null || request.getOrigen().isBlank() || request.getDestino() == null || request.getDestino().isBlank()
                || request.getCantidadPasajeros() == null || request.getCantidadPasajeros() < 1 || request.getCantidadPasajeros() > 50
                || request.getTipoServicio() == null || !List.of("SR001", "SR002", "SR003", "SR004").contains(request.getTipoServicio()) || request.getFechaHora() == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Datos del viaje inválidos");
        if (!request.getFechaHora().isAfter(java.time.LocalDateTime.now()) || request.getOrigen().trim().equalsIgnoreCase(request.getDestino().trim()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La fecha debe ser futura y la ruta debe tener destinos distintos");
        Usuario cliente = usuarioRepository.findByEmail(emailCliente)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));

        Viaje viaje = new Viaje();
        viaje.setOrigen(request.getOrigen());
        viaje.setDestino(request.getDestino());
        viaje.setCantidadPasajeros(request.getCantidadPasajeros());
        viaje.setTipoServicio(request.getTipoServicio());
        viaje.setFechaHora(request.getFechaHora());
        viaje.setEstado("PENDIENTE");
        viaje.setCliente(cliente);

        return viajeRepository.save(viaje);
    }

    public Viaje asignarVehiculoYConductor(Long viajeId, AsignacionRequest request) {
        if (request.getVehiculoId() == null || request.getConductorId() == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecciona recursos");
        Viaje viaje = viajeRepository.buscarParaActualizar(viajeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Viaje no encontrado"));
        Vehiculo vehiculo = vehiculoRepository.buscarParaActualizar(request.getVehiculoId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vehículo no encontrado"));
        Usuario conductor = usuarioRepository.buscarParaActualizar(request.getConductorId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Conductor no encontrado"));

        if (!"PENDIENTE".equals(viaje.getEstado()) || !"DISPONIBLE".equals(vehiculo.getEstado())
                || "VENCIDO".equals(vehiculo.getAlertaMantenimiento()) || !"CONDUCTOR".equals(conductor.getRol()) || vehiculo.getCapacidad() < viaje.getCantidadPasajeros()
                || viajeRepository.findByConductorId(conductor.getId()).stream().anyMatch(v -> List.of("ASIGNADO", "EN_CURSO", "CON_RETRASO").contains(v.getEstado()))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Recursos no disponibles o capacidad insuficiente");
        }
        viaje.setVehiculo(vehiculo);
        viaje.setConductor(conductor);
        viaje.setEstado("ASIGNADO");

        vehiculo.setEstado("EN_RUTA");
        vehiculoRepository.save(vehiculo);

        return viajeRepository.save(viaje);
    }

    public Viaje actualizarEstado(Long viajeId, String nuevoEstado, String email) {
        Viaje viaje = viajeRepository.buscarParaActualizar(viajeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Viaje no encontrado"));
        Usuario actor = usuarioRepository.findByEmail(email).orElseThrow();
        if (!"ADMIN".equals(actor.getRol()) && (viaje.getConductor() == null || !viaje.getConductor().getId().equals(actor.getId())))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Viaje ajeno");
        String actual = viaje.getEstado();
        if (nuevoEstado == null || !(("ASIGNADO".equals(actual) && "EN_CURSO".equals(nuevoEstado))
                || (List.of("EN_CURSO", "CON_RETRASO").contains(actual) && List.of("EN_CURSO", "CON_RETRASO", "FINALIZADO").contains(nuevoEstado))))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cambio de estado inválido");
        viaje.setEstado(nuevoEstado);
        if ("FINALIZADO".equals(nuevoEstado) && viaje.getVehiculo() != null) {
            viaje.getVehiculo().setEstado("DISPONIBLE");
            vehiculoRepository.save(viaje.getVehiculo());
        }
        return viajeRepository.save(viaje);
    }

    public Viaje calificarViaje(Long viajeId, Integer calificacion, String email) {
        Viaje viaje = viajeRepository.buscarParaActualizar(viajeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Viaje no encontrado"));
        if (!viaje.getCliente().getEmail().equals(email)) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Viaje ajeno");
        if (calificacion == null || calificacion < 1 || calificacion > 5) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Calificación entre 1 y 5");
        if (!"FINALIZADO".equals(viaje.getEstado()) || viaje.getCalificacion() != null) throw new ResponseStatusException(HttpStatus.CONFLICT, "Viaje no calificable");
        viaje.setCalificacion(calificacion);
        return viajeRepository.save(viaje);
    }

    public Viaje cancelarViaje(Long id, String email) {
        Viaje viaje = viajeRepository.buscarParaActualizar(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Viaje no encontrado"));
        if (!viaje.getCliente().getEmail().equals(email)) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Viaje ajeno");
        if (!"PENDIENTE".equals(viaje.getEstado())) throw new ResponseStatusException(HttpStatus.CONFLICT, "Solo se cancelan solicitudes pendientes");
        viaje.setEstado("CANCELADO");
        return viajeRepository.save(viaje);
    }

    public void eliminarViaje(Long viajeId) {
        if (!viajeRepository.existsById(viajeId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Viaje no encontrado");
        }
        Viaje viaje = viajeRepository.buscarParaActualizar(viajeId).orElseThrow();
        if (!"PENDIENTE".equals(viaje.getEstado())) throw new ResponseStatusException(HttpStatus.CONFLICT, "Solo se eliminan solicitudes pendientes");
        viajeRepository.deleteById(viajeId);
    }
}
