package cl.aromedelite.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

// Los nombres de los campos son iguales a los del frontend (precio_oferta incluido)
public record ProductoDto(
        Long id,
        String slug,
        @NotBlank String nombre,
        @NotBlank String marca,
        @NotBlank @Pattern(regexp = "Masculinos|Femeninos|Unisex", message = "Categoría inválida") String categoria,
        String descripcion,
        @NotNull @Positive Integer precio,
        @Positive Integer precio_oferta,
        @NotNull @PositiveOrZero Integer stock,
        @NotBlank String imagen) {
}
