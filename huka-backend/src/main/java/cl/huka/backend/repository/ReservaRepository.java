package cl.huka.backend.repository;

import cl.huka.backend.model.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    List<Reserva> findAllByOrderByCreadaEnDesc();

    List<Reserva> findByUsuarioEmailOrderByCreadaEnDesc(String email);

    /** Hay solape si otra reserva activa de la misma cabaña cruza el rango pedido. */
    @Query("""
           select count(r) > 0 from Reserva r
           where r.cabana.id = :cabanaId
             and r.estado <> cl.huka.backend.model.EstadoReserva.CANCELADA
             and r.checkin < :checkout
             and r.checkout > :checkin
           """)
    boolean existeSolape(@Param("cabanaId") Long cabanaId,
                         @Param("checkin") LocalDate checkin,
                         @Param("checkout") LocalDate checkout);
}
