package cl.aromedelite.api.dto;

import cl.aromedelite.api.model.Rol;
import jakarta.validation.constraints.NotNull;

public record CambioRol(@NotNull Rol rol) {
}
