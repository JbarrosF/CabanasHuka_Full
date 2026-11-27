package cl.huka.backend.service;

import cl.huka.backend.dto.AuthResponse;
import cl.huka.backend.dto.LoginRequest;
import cl.huka.backend.dto.RegisterRequest;
import cl.huka.backend.model.Rol;
import cl.huka.backend.model.Usuario;
import cl.huka.backend.repository.UsuarioRepository;
import cl.huka.backend.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UsuarioRepository usuarios, PasswordEncoder encoder, JwtService jwt) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    /** Todo registro público crea un CLIENTE. El rol ADMIN nunca se puede pedir desde la API. */
    public AuthResponse registrar(RegisterRequest req) {
        String email = req.email().trim().toLowerCase();
        if (usuarios.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una cuenta con ese correo");
        }
        Usuario u = new Usuario();
        u.setNombre(req.nombre().trim());
        u.setEmail(email);
        u.setPassword(encoder.encode(req.password()));
        u.setRol(Rol.CLIENTE);
        return respuesta(usuarios.save(u));
    }

    public AuthResponse login(LoginRequest req) {
        Usuario u = usuarios.findByEmail(req.email().trim().toLowerCase())
                .filter(x -> encoder.matches(req.password(), x.getPassword()))
                // Mismo mensaje si falla el correo o la clave: no revela qué cuentas existen.
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos"));
        return respuesta(u);
    }

    private AuthResponse respuesta(Usuario u) {
        return new AuthResponse(jwt.generar(u), u.getEmail(), u.getNombre(), u.getRol().name());
    }
}
