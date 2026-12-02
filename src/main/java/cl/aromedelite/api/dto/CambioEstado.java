package cl.aromedelite.api.dto;

import cl.aromedelite.api.model.EstadoPedido;
import jakarta.validation.constraints.NotNull;

public record CambioEstado(@NotNull EstadoPedido estado) {
}
