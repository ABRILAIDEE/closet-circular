package mx.utez.closet.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PuntoRequest(
        @NotBlank(message = "es obligatorio") @Size(max = 80) String nombre,
        @NotBlank(message = "es obligatoria") @Size(max = 160) String direccion) {
}
