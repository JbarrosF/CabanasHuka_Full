package cl.huka.backend.dto;

import jakarta.validation.constraints.NotBlank;

/** Cuerpo para cambiar el estado de una cabaña (DISPONIBLE/RESERVADA) o de una reserva (PENDIENTE/CONFIRMADA/CANCELADA). */
public record EstadoRequest(@NotBlank(message = "El estado es obligatorio") String estado) {}
