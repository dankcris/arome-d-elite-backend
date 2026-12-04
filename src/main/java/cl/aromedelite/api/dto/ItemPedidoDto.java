package cl.aromedelite.api.dto;

public record ItemPedidoDto(Long productoId, String nombre, int precioUnitario, int cantidad, int subtotal) {
}
