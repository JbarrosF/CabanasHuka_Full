package cl.huka.backend.service;

import cl.huka.backend.dto.CabanaRequest;
import cl.huka.backend.dto.CabanaResponse;
import cl.huka.backend.model.Cabana;
import cl.huka.backend.model.EstadoCabana;
import cl.huka.backend.repository.CabanaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class CabanaService {

    private final CabanaRepository repo;

    public CabanaService(CabanaRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public List<CabanaResponse> listar() {
        return repo.findAll().stream().map(CabanaResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public CabanaResponse obtener(Long id) {
        return CabanaResponse.de(buscar(id));
    }

    public CabanaResponse crear(CabanaRequest req) {
        String codigo = req.codigo().trim().toLowerCase();
        if (repo.existsByCodigo(codigo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una cabaña con el código " + codigo);
        }
        Cabana c = new Cabana();
        aplicar(c, req);
        return CabanaResponse.de(repo.save(c));
    }

    public CabanaResponse actualizar(Long id, CabanaRequest req) {
        Cabana c = buscar(id);
        String codigo = req.codigo().trim().toLowerCase();
        if (!c.getCodigo().equals(codigo) && repo.existsByCodigo(codigo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una cabaña con el código " + codigo);
        }
        aplicar(c, req);
        return CabanaResponse.de(repo.save(c));
    }

    public CabanaResponse cambiarEstado(Long id, String estado) {
        Cabana c = buscar(id);
        try {
            c.setEstado(EstadoCabana.valueOf(estado.trim().toUpperCase()));
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Estado inválido. Usa DISPONIBLE o RESERVADA");
        }
        return CabanaResponse.de(repo.save(c));
    }

    public void eliminar(Long id) {
        repo.delete(buscar(id)); // si tiene reservas, la BD lanza error de integridad -> 409 (ver GlobalExceptionHandler)
        repo.flush();
    }

    private Cabana buscar(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cabaña no encontrada"));
    }

    private void aplicar(Cabana c, CabanaRequest r) {
        c.setCodigo(r.codigo().trim().toLowerCase());
        c.setNombre(r.nombre().trim());
        c.setCapacidad(r.capacidad().trim());
        c.setMaxHuespedes(r.maxHuespedes());
        c.setPrecio(r.precio());
        c.setDescripcion(r.descripcion());
        c.setImagen(r.imagen());
        c.setServicios(r.servicios() == null ? new ArrayList<>() : new ArrayList<>(r.servicios()));
    }
}
