package cl.huka.backend.dto;

import cl.huka.backend.model.Cabana;

import java.util.List;

public record CabanaResponse(Long id, String codigo, String nombre, String capacidad, int maxHuespedes,
                             int precio, String descripcion, String imagen, List<String> servicios, String estado) {
    public static CabanaResponse de(Cabana c) {
        return new CabanaResponse(c.getId(), c.getCodigo(), c.getNombre(), c.getCapacidad(), c.getMaxHuespedes(),
                c.getPrecio(), c.getDescripcion(), c.getImagen(), List.copyOf(c.getServicios()), c.getEstado().name());
    }
}
