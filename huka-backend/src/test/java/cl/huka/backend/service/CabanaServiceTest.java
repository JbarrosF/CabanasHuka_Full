package cl.huka.backend.service;

import cl.huka.backend.dto.CabanaRequest;
import cl.huka.backend.dto.CabanaResponse;
import cl.huka.backend.model.Cabana;
import cl.huka.backend.model.EstadoCabana;
import cl.huka.backend.repository.CabanaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CabanaServiceTest {

    @Mock
    private CabanaRepository repo;

    @InjectMocks
    private CabanaService service;

    private CabanaRequest crearRequest() {
        return new CabanaRequest(
                " ROBLE ",
                " Cabaña Roble ",
                "Familiar",
                5,
                50000,
                "Cabaña para cinco personas",
                "roble.jpg",
                List.of("WiFi", "Piscina")
        );
    }

    @Test
    void listarDebeRetornarLasCabanas() {
        Cabana cabana = new Cabana();
        cabana.setId(1L);
        cabana.setCodigo("roble");
        cabana.setNombre("Cabaña Roble");
        cabana.setCapacidad("Familiar");
        cabana.setMaxHuespedes(5);
        cabana.setPrecio(50000);
        cabana.setEstado(EstadoCabana.DISPONIBLE);

        when(repo.findAll()).thenReturn(List.of(cabana));

        List<CabanaResponse> resultado = service.listar();

        assertEquals(1, resultado.size());
        assertEquals("Cabaña Roble", resultado.get(0).nombre());
        assertEquals("roble", resultado.get(0).codigo());

        verify(repo).findAll();
    }

    @Test
    void crearDebeGuardarCabanaConCodigoNormalizado() {
        when(repo.existsByCodigo("roble")).thenReturn(false);

        when(repo.save(any(Cabana.class))).thenAnswer(invocation -> {
            Cabana guardada = invocation.getArgument(0);
            guardada.setId(1L);
            return guardada;
        });

        CabanaResponse resultado = service.crear(crearRequest());

        assertEquals(1L, resultado.id());
        assertEquals("roble", resultado.codigo());
        assertEquals("Cabaña Roble", resultado.nombre());
        assertEquals(5, resultado.maxHuespedes());
        assertEquals(50000, resultado.precio());
        assertEquals("DISPONIBLE", resultado.estado());

        verify(repo).save(any(Cabana.class));
    }

    @Test
    void crearDebeRechazarCodigoDuplicado() {
        when(repo.existsByCodigo("roble")).thenReturn(true);

        ResponseStatusException excepcion = assertThrows(
                ResponseStatusException.class,
                () -> service.crear(crearRequest())
        );

        assertEquals(409, excepcion.getStatusCode().value());

        verify(repo, never()).save(any(Cabana.class));
    }

    @Test
    void obtenerDebeLanzarErrorCuandoCabanaNoExiste() {
        when(repo.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException excepcion = assertThrows(
                ResponseStatusException.class,
                () -> service.obtener(99L)
        );

        assertEquals(404, excepcion.getStatusCode().value());
    }

    @Test
    void cambiarEstadoDebeRechazarEstadoInvalido() {
        Cabana cabana = new Cabana();
        cabana.setId(1L);
        cabana.setCodigo("roble");
        cabana.setNombre("Cabaña Roble");
        cabana.setCapacidad("Familiar");
        cabana.setMaxHuespedes(5);
        cabana.setPrecio(50000);

        when(repo.findById(1L)).thenReturn(Optional.of(cabana));

        ResponseStatusException excepcion = assertThrows(
                ResponseStatusException.class,
                () -> service.cambiarEstado(1L, "OCUPADA")
        );

        assertEquals(400, excepcion.getStatusCode().value());

        verify(repo, never()).save(any(Cabana.class));
    }
}
