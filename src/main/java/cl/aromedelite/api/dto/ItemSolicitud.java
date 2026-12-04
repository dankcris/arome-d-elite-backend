package cl.aromedelite.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ItemSolicitud(@NotNull Long productoId, @NotNull @Min(1) Integer cantidad) {
}
