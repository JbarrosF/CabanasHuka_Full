package cl.huka.backend.service;

import cl.huka.backend.dto.ReservaRequest;
import cl.huka.backend.dto.ReservaResponse;
import cl.huka.backend.model.*;
import cl.huka.backend.repository.CabanaRepository;
import cl.huka.backend.repository.ReservaRepository;
import cl.huka.backend.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservaServiceTest {

    @Mock
    private ReservaRepository reservas;

    @Mock
    private CabanaRepository cabanas;

    @Mock
    private UsuarioRepository usuarios;

    @InjectMocks
    private ReservaService service;

    private Cabana crearCabana() {
        Cabana cabana = new Cabana();
        cabana.setId(1L);
        cabana.setCodigo("roble");
        cabana.setNombre("Cabaña Roble");
        cabana.setCapacidad("Familiar");
        cabana.setMaxHuespedes(5);
        cabana.setPrecio(50000);
        cabana.setEstado(EstadoCabana.DISPONIBLE);
        return cabana;
    }

    private ReservaRequest crearRequest(LocalDate checkin, LocalDate checkout, int personas) {
        return new ReservaRequest(
                1L,
                " Juan Perez ",
                " JUAN@GMAIL.COM ",
                "912345678",
                checkin,
                checkout,
                personas
        );
    }

    @Test
    void crearDebeGuardarReservaYCalcularTotal() {
        Cabana cabana = crearCabana();
        LocalDate llegada = LocalDate.now().plusDays(10);
        LocalDate salida = llegada.plusDays(2);

        when(cabanas.findById(1L)).thenReturn(Optional.of(cabana));
        when(reservas.existeSolape(1L, llegada, salida)).thenReturn(false);
        when(reservas.save(any(Reserva.class))).thenAnswer(invocation -> {
            Reserva reserva = invocation.getArgument(0);
            reserva.setId(1L);
            return reserva;
        });

        ReservaResponse resultado = service.crear(
                crearRequest(llegada, salida, 3),
                null
        );

        assertEquals(1L, resultado.id());
        assertEquals("Cabaña Roble", resultado.cabanaNombre());
        assertEquals("Juan Perez", resultado.nombre());
        assertEquals("juan@gmail.com", resultado.email());
        assertEquals(2, resultado.noches());
        assertEquals(3, resultado.personas());
        assertEquals(100000, resultado.total());
        assertEquals("PENDIENTE", resultado.estado());

        verify(reservas).save(any(Reserva.class));
    }

    @Test
    void crearDebeRechazarFechaPasada() {
        Cabana cabana = crearCabana();
        LocalDate llegada = LocalDate.now().minusDays(1);

        when(cabanas.findById(1L)).thenReturn(Optional.of(cabana));

        ResponseStatusException excepcion = assertThrows(
                ResponseStatusException.class,
                () -> service.crear(
                        crearRequest(llegada, llegada.plusDays(2), 2),
                        null
                )
        );

        assertEquals(400, excepcion.getStatusCode().value());
        verify(reservas, never()).save(any(Reserva.class));
    }

    @Test
    void crearDebeRechazarSalidaAnteriorOIgualALlegada() {
        Cabana cabana = crearCabana();
        LocalDate llegada = LocalDate.now().plusDays(10);

        when(cabanas.findById(1L)).thenReturn(Optional.of(cabana));

        ResponseStatusException excepcion = assertThrows(
                ResponseStatusException.class,
                () -> service.crear(
                        crearRequest(llegada, llegada, 2),
                        null
                )
        );

        assertEquals(400, excepcion.getStatusCode().value());
        verify(reservas, never()).save(any(Reserva.class));
    }

    @Test
    void crearDebeRechazarCabanaReservada() {
        Cabana cabana = crearCabana();
        cabana.setEstado(EstadoCabana.RESERVADA);

        LocalDate llegada = LocalDate.now().plusDays(10);

        when(cabanas.findById(1L)).thenReturn(Optional.of(cabana));

        ResponseStatusException excepcion = assertThrows(
                ResponseStatusException.class,
                () -> service.crear(
                        crearRequest(llegada, llegada.plusDays(2), 2),
                        null
                )
        );

        assertEquals(409, excepcion.getStatusCode().value());
        verify(reservas, never()).save(any(Reserva.class));
    }

    @Test
    void crearDebeRechazarCantidadDePersonasSuperiorALaCapacidad() {
        Cabana cabana = crearCabana();
        LocalDate llegada = LocalDate.now().plusDays(10);

        when(cabanas.findById(1L)).thenReturn(Optional.of(cabana));

        ResponseStatusException excepcion = assertThrows(
                ResponseStatusException.class,
                () -> service.crear(
                        crearRequest(llegada, llegada.plusDays(2), 6),
                        null
                )
        );

        assertEquals(400, excepcion.getStatusCode().value());
        verify(reservas, never()).save(any(Reserva.class));
    }

    @Test
    void crearDebeRechazarFechasQueSeSuperponen() {
        Cabana cabana = crearCabana();
        LocalDate llegada = LocalDate.now().plusDays(10);
        LocalDate salida = llegada.plusDays(3);

        when(cabanas.findById(1L)).thenReturn(Optional.of(cabana));
        when(reservas.existeSolape(1L, llegada, salida)).thenReturn(true);

        ResponseStatusException excepcion = assertThrows(
                ResponseStatusException.class,
                () -> service.crear(
                        crearRequest(llegada, salida, 2),
                        null
                )
        );

        assertEquals(409, excepcion.getStatusCode().value());
        verify(reservas, never()).save(any(Reserva.class));
    }

    @Test
    void obtenerDebeRechazarReservaDeOtroCliente() {
        Usuario propietario = new Usuario();
        propietario.setEmail("otro@gmail.com");

        Reserva reserva = new Reserva();
        reserva.setId(1L);
        reserva.setCabana(crearCabana());
        reserva.setUsuario(propietario);

        when(reservas.findById(1L)).thenReturn(Optional.of(reserva));

        ResponseStatusException excepcion = assertThrows(
                ResponseStatusException.class,
                () -> service.obtener(1L, "juan@gmail.com", false)
        );

        assertEquals(403, excepcion.getStatusCode().value());
    }

    @Test
    void cancelarDebePermitirAlPropietarioCancelarSuReserva() {
        Usuario propietario = new Usuario();
        propietario.setEmail("juan@gmail.com");

        Reserva reserva = new Reserva();
        reserva.setId(1L);
        reserva.setCabana(crearCabana());
        reserva.setUsuario(propietario);
        reserva.setNombre("Juan Perez");
        reserva.setEmail("juan@gmail.com");
        reserva.setTelefono("912345678");
        reserva.setCheckin(LocalDate.now().plusDays(10));
        reserva.setCheckout(LocalDate.now().plusDays(12));
        reserva.setPersonas(2);
        reserva.setTotal(100000);
        reserva.setEstado(EstadoReserva.PENDIENTE);

        when(reservas.findById(1L)).thenReturn(Optional.of(reserva));
        when(reservas.save(any(Reserva.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ReservaResponse resultado = service.cancelar(
                1L,
                "juan@gmail.com",
                false
        );

        assertEquals("CANCELADA", resultado.estado());
        verify(reservas).save(reserva);
    }
}
