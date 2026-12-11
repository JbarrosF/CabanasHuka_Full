package cl.huka.backend.service;

import cl.huka.backend.dto.AuthResponse;
import cl.huka.backend.dto.LoginRequest;
import cl.huka.backend.dto.RegisterRequest;
import cl.huka.backend.model.Rol;
import cl.huka.backend.model.Usuario;
import cl.huka.backend.repository.UsuarioRepository;
import cl.huka.backend.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UsuarioRepository usuarios;

    @Mock
    private PasswordEncoder encoder;

    @Mock
    private JwtService jwt;

    @InjectMocks
    private AuthService service;

    @Test
    void registrarDebeCrearUsuarioComoCliente() {
        RegisterRequest request = new RegisterRequest(
                "Juan Perez",
                "juan@gmail.com",
                "clave123"
        );

        when(usuarios.existsByEmail("juan@gmail.com")).thenReturn(false);
        when(encoder.encode("clave123")).thenReturn("clave-encriptada");
        when(usuarios.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(jwt.generar(any(Usuario.class))).thenReturn("token-prueba");

        AuthResponse resultado = service.registrar(request);

        assertEquals("juan@gmail.com", resultado.email());
        assertEquals("Juan Perez", resultado.nombre());
        assertEquals("CLIENTE", resultado.rol());
        assertEquals("token-prueba", resultado.token());

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarios).save(captor.capture());

        Usuario guardado = captor.getValue();

        assertEquals("Juan Perez", guardado.getNombre());
        assertEquals("juan@gmail.com", guardado.getEmail());
        assertEquals("clave-encriptada", guardado.getPassword());
        assertEquals(Rol.CLIENTE, guardado.getRol());
    }

    @Test
    void registrarDebeNormalizarCorreoYNombre() {
        RegisterRequest request = new RegisterRequest(
                " Juan Perez ",
                " JUAN@GMAIL.COM ",
                "clave123"
        );

        when(usuarios.existsByEmail("juan@gmail.com")).thenReturn(false);
        when(encoder.encode("clave123")).thenReturn("clave-encriptada");
        when(usuarios.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(jwt.generar(any(Usuario.class))).thenReturn("token-prueba");

        AuthResponse resultado = service.registrar(request);

        assertEquals("Juan Perez", resultado.nombre());
        assertEquals("juan@gmail.com", resultado.email());
    }

    @Test
    void registrarDebeRechazarCorreoDuplicado() {
        RegisterRequest request = new RegisterRequest(
                "Juan Perez",
                "juan@gmail.com",
                "clave123"
        );

        when(usuarios.existsByEmail("juan@gmail.com")).thenReturn(true);

        ResponseStatusException excepcion = assertThrows(
                ResponseStatusException.class,
                () -> service.registrar(request)
        );

        assertEquals(409, excepcion.getStatusCode().value());

        verify(usuarios, never()).save(any(Usuario.class));
    }

    @Test
    void loginDebeAceptarCredencialesCorrectas() {
        LoginRequest request = new LoginRequest(
                " JUAN@GMAIL.COM ",
                "clave123"
        );

        Usuario usuario = new Usuario();
        usuario.setNombre("Juan Perez");
        usuario.setEmail("juan@gmail.com");
        usuario.setPassword("clave-encriptada");
        usuario.setRol(Rol.CLIENTE);

        when(usuarios.findByEmail("juan@gmail.com")).thenReturn(Optional.of(usuario));
        when(encoder.matches("clave123", "clave-encriptada")).thenReturn(true);
        when(jwt.generar(usuario)).thenReturn("token-login");

        AuthResponse resultado = service.login(request);

        assertEquals("token-login", resultado.token());
        assertEquals("juan@gmail.com", resultado.email());
        assertEquals("Juan Perez", resultado.nombre());
        assertEquals("CLIENTE", resultado.rol());

        verify(encoder).matches("clave123", "clave-encriptada");
    }

    @Test
    void loginDebeRechazarContrasenaIncorrecta() {
        LoginRequest request = new LoginRequest(
                "juan@gmail.com",
                "incorrecta"
        );

        Usuario usuario = new Usuario();
        usuario.setEmail("juan@gmail.com");
        usuario.setPassword("clave-encriptada");
        usuario.setRol(Rol.CLIENTE);

        when(usuarios.findByEmail("juan@gmail.com")).thenReturn(Optional.of(usuario));
        when(encoder.matches("incorrecta", "clave-encriptada")).thenReturn(false);

        ResponseStatusException excepcion = assertThrows(
                ResponseStatusException.class,
                () -> service.login(request)
        );

        assertEquals(401, excepcion.getStatusCode().value());

        verify(jwt, never()).generar(any(Usuario.class));
    }
}
