package cl.huka.backend.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record ReservaRequest(
        @NotNull(message = "Debes elegir una cabaña") Long cabanaId,
        @NotBlank(message = "El nombre es obligatorio") String nombre,
        @NotBlank(message = "El correo es obligatorio") @Email(message = "Correo inválido") String email,
        @NotBlank(message = "El teléfono es obligatorio")
        @Pattern(regexp = "\\d{9}", message = "El teléfono debe tener 9 números") String telefono,
        @NotNull(message = "La fecha de llegada es obligatoria") LocalDate checkin,
        @NotNull(message = "La fecha de salida es obligatoria") LocalDate checkout,
        @Min(value = 1, message = "Debe haber al menos 1 persona") int personas) {}
