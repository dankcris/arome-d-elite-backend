package cl.aromedelite.api.dto;

import cl.aromedelite.api.model.EstadoPedido;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoDto(
        Long id,
        LocalDateTime fecha,
        EstadoPedido estado,
        int total,
        String cliente,
        List<ItemPedidoDto> items) {
}
