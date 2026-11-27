package cl.huka.backend.controller;

import cl.huka.backend.dto.CabanaRequest;
import cl.huka.backend.dto.CabanaResponse;
import cl.huka.backend.dto.EstadoRequest;
import cl.huka.backend.service.CabanaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cabanas")
@Tag(name = "Cabañas", description = "CRUD de cabañas. Leer es público; crear/editar/borrar requiere rol ADMIN")
public class CabanaController {

    private final CabanaService service;

    public CabanaController(CabanaService service) {
        this.service = service;
    }

    @Operation(summary = "Listar cabañas (público)")
    @GetMapping
    public List<CabanaResponse> listar() {
        return service.listar();
    }

    @Operation(summary = "Obtener una cabaña por id (público)")
    @GetMapping("/{id}")
    public CabanaResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @Operation(summary = "Crear cabaña (ADMIN)", security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CabanaResponse crear(@Valid @RequestBody CabanaRequest req) {
        return service.crear(req);
    }

    @Operation(summary = "Actualizar cabaña (ADMIN)", security = @SecurityRequirement(name = "bearerAuth"))
    @PutMapping("/{id}")
    public CabanaResponse actualizar(@PathVariable Long id, @Valid @RequestBody CabanaRequest req) {
        return service.actualizar(id, req);
    }

    @Operation(summary = "Cambiar estado DISPONIBLE/RESERVADA (ADMIN)", security = @SecurityRequirement(name = "bearerAuth"))
    @PatchMapping("/{id}/estado")
    public CabanaResponse cambiarEstado(@PathVariable Long id, @Valid @RequestBody EstadoRequest req) {
        return service.cambiarEstado(id, req.estado());
    }

    @Operation(summary = "Eliminar cabaña (ADMIN)", security = @SecurityRequirement(name = "bearerAuth"))
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
