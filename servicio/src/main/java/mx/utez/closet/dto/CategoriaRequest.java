package mx.utez.closet.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoriaRequest(@NotBlank(message = "es obligatorio") @Size(max = 50) String nombre) {
}
