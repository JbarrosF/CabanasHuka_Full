package cl.huka.backend.dto;

import cl.huka.backend.model.Reserva;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public record ReservaResponse(Long id, Long cabanaId, String cabanaNombre, String nombre, String email, String telefono,
                              LocalDate checkin, LocalDate checkout, long noches, int personas, int total,
                              String estado, LocalDateTime creadaEn) {
    public static ReservaResponse de(Reserva r) {
        return new ReservaResponse(r.getId(), r.getCabana().getId(), r.getCabana().getNombre(), r.getNombre(),
                r.getEmail(), r.getTelefono(), r.getCheckin(), r.getCheckout(),
                ChronoUnit.DAYS.between(r.getCheckin(), r.getCheckout()), r.getPersonas(), r.getTotal(),
                r.getEstado().name(), r.getCreadaEn());
    }
}
