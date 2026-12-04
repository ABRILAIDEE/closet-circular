package mx.utez.closet.dto;

import jakarta.validation.constraints.NotNull;

public record PedidoRequest(
        @NotNull(message = "es obligatoria") Long prendaId,
        @NotNull(message = "es obligatorio") Long puntoId) {
}
