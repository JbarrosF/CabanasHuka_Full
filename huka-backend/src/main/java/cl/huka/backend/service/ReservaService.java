package cl.huka.backend.service;

import cl.huka.backend.dto.ReservaRequest;
import cl.huka.backend.dto.ReservaResponse;
import cl.huka.backend.model.*;
import cl.huka.backend.repository.CabanaRepository;
import cl.huka.backend.repository.ReservaRepository;
import cl.huka.backend.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@Transactional
public class ReservaService {

    private final ReservaRepository reservas;
    private final CabanaRepository cabanas;
    private final UsuarioRepository usuarios;

    public ReservaService(ReservaRepository reservas, CabanaRepository cabanas, UsuarioRepository usuarios) {
        this.reservas = reservas;
        this.cabanas = cabanas;
        this.usuarios = usuarios;
    }

    /**
     * Reglas de negocio de una reserva. El servidor recalcula todo (noches, total) y no confía
     * en lo que calcule el navegador.
     *
     * @param emailUsuario correo del usuario autenticado, o null si reserva como invitado
     */
    public ReservaResponse crear(ReservaRequest req, String emailUsuario) {
        Cabana cabana = cabanas.findById(req.cabanaId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cabaña no encontrada"));

        if (cabana.getEstado() == EstadoCabana.RESERVADA) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, cabana.getNombre() + " no está disponible por ahora");
        }
        if (req.checkin().isBefore(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La llegada no puede ser una fecha pasada");
        }
        long noches = ChronoUnit.DAYS.between(req.checkin(), req.checkout());
        if (noches < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La salida debe ser posterior a la llegada");
        }
        if (req.personas() > cabana.getMaxHuespedes()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    cabana.getNombre() + " admite hasta " + cabana.getMaxHuespedes() + " personas");
        }
        if (reservas.existeSolape(cabana.getId(), req.checkin(), req.checkout())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La cabaña ya está reservada en esas fechas");
        }

        Reserva r = new Reserva();
        r.setCabana(cabana);
        r.setNombre(req.nombre().trim());
        r.setEmail(req.email().trim().toLowerCase());
        r.setTelefono(req.telefono());
        r.setCheckin(req.checkin());
        r.setCheckout(req.checkout());
        r.setPersonas(req.personas());
        r.setTotal((int) noches * cabana.getPrecio());
        r.setEstado(EstadoReserva.PENDIENTE);
        if (emailUsuario != null) {
            usuarios.findByEmail(emailUsuario).ifPresent(r::setUsuario);
        }
        return ReservaResponse.de(reservas.save(r));
    }

    @Transactional(readOnly = true)
    public List<ReservaResponse> listarTodas() {
        return reservas.findAllByOrderByCreadaEnDesc().stream().map(ReservaResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public List<ReservaResponse> listarMias(String email) {
        return reservas.findByUsuarioEmailOrderByCreadaEnDesc(email).stream().map(ReservaResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public ReservaResponse obtener(Long id, String email, boolean esAdmin) {
        return ReservaResponse.de(buscarConPermiso(id, email, esAdmin));
    }

    public ReservaResponse cambiarEstado(Long id, String estado) {
        Reserva r = buscar(id);
        try {
            r.setEstado(EstadoReserva.valueOf(estado.trim().toUpperCase()));
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Estado inválido. Usa PENDIENTE, CONFIRMADA o CANCELADA");
        }
        return ReservaResponse.de(reservas.save(r));
    }

    /** Un cliente solo puede cancelar SUS reservas; el admin puede cancelar cualquiera. */
    public ReservaResponse cancelar(Long id, String email, boolean esAdmin) {
        Reserva r = buscarConPermiso(id, email, esAdmin);
        r.setEstado(EstadoReserva.CANCELADA);
        return ReservaResponse.de(reservas.save(r));
    }

    public void eliminar(Long id) {
        reservas.delete(buscar(id));
    }

    private Reserva buscar(Long id) {
        return reservas.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reserva no encontrada"));
    }

    private Reserva buscarConPermiso(Long id, String email, boolean esAdmin) {
        Reserva r = buscar(id);
        boolean esDueno = r.getUsuario() != null && r.getUsuario().getEmail().equals(email);
        if (!esAdmin && !esDueno) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No tienes permiso sobre esta reserva");
        }
        return r;
    }
}
