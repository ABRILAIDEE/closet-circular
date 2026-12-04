package mx.utez.closet.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import mx.utez.closet.model.Condicion;

import java.math.BigDecimal;

public record PrendaRequest(
        @NotBlank(message = "es obligatorio") @Size(max = 80) String titulo,
        @NotBlank(message = "es obligatoria") @Size(max = 500) String descripcion,
        @NotBlank(message = "es obligatoria") @Size(max = 10) String talla,
        @NotNull(message = "es obligatorio") @DecimalMin(value = "1", message = "debe ser al menos $1")
        @DecimalMax(value = "99999", message = "es demasiado alto")
        @Digits(integer = 5, fraction = 2, message = "acepta hasta 2 decimales") BigDecimal precio,
        @NotNull(message = "es obligatoria") Condicion condicion,
        @NotNull(message = "es obligatoria") Long categoriaId) {
}
