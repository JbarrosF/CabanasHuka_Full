package cl.huka.backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

public record CabanaRequest(
        @NotBlank(message = "El código es obligatorio") String codigo,
        @NotBlank(message = "El nombre es obligatorio") String nombre,
        @NotBlank(message = "La capacidad es obligatoria") String capacidad,
        @Min(value = 1, message = "Debe admitir al menos 1 huésped") int maxHuespedes,
        @Min(value = 1, message = "El precio debe ser mayor a 0") int precio,
        String descripcion,
        String imagen,
        List<String> servicios) {}
