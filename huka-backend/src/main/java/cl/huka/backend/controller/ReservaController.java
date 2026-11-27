package cl.huka.backend.controller;

import cl.huka.backend.dto.EstadoRequest;
import cl.huka.backend.dto.ReservaRequest;
import cl.huka.backend.dto.ReservaResponse;
import cl.huka.backend.service.ReservaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservas")
@Tag(name = "Reservas", description = "Crear reservas (público), ver las propias (autenticado) y administrar todas (ADMIN)")
public class ReservaController {

    private final ReservaService service;

    public ReservaController(ReservaService service) {
        this.service = service;
    }

    @Operation(summary = "Crear reserva (invitado o usuario logueado)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservaResponse crear(@Valid @RequestBody ReservaRequest req, Authentication auth) {
        return service.crear(req, estaLogueado(auth) ? auth.getName() : null);
    }

    @Operation(summary = "Listar todas las reservas (ADMIN)", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping
    public List<ReservaResponse> listar() {
        return service.listarTodas();
    }

    @Operation(summary = "Listar mis reservas", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/mis")
    public List<ReservaResponse> mias(Authentication auth) {
        return service.listarMias(auth.getName());
    }

    @Operation(summary = "Obtener una reserva (dueño o ADMIN)", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/{id}")
    public ReservaResponse obtener(@PathVariable Long id, Authentication auth) {
        return service.obtener(id, auth.getName(), esAdmin(auth));
    }

    @Operation(summary = "Cambiar estado de una reserva (ADMIN)", security = @SecurityRequirement(name = "bearerAuth"))
    @PatchMapping("/{id}/estado")
    public ReservaResponse cambiarEstado(@PathVariable Long id, @Valid @RequestBody EstadoRequest req) {
        return service.cambiarEstado(id, req.estado());
    }

    @Operation(summary = "Cancelar una reserva (dueño o ADMIN)", security = @SecurityRequirement(name = "bearerAuth"))
    @PatchMapping("/{id}/cancelar")
    public ReservaResponse cancelar(@PathVariable Long id, Authentication auth) {
        return service.cancelar(id, auth.getName(), esAdmin(auth));
    }

    @Operation(summary = "Eliminar una reserva (ADMIN)", security = @SecurityRequirement(name = "bearerAuth"))
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }

    private boolean estaLogueado(Authentication auth) {
        return auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken);
    }

    private boolean esAdmin(Authentication auth) {
        return auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }
}
