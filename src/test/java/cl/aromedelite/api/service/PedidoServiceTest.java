package cl.aromedelite.api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import cl.aromedelite.api.dto.ItemSolicitud;
import cl.aromedelite.api.dto.PedidoDto;
import cl.aromedelite.api.exception.ApiException;
import cl.aromedelite.api.model.EstadoPedido;
import cl.aromedelite.api.model.Pedido;
import cl.aromedelite.api.model.Producto;
import cl.aromedelite.api.model.Rol;
import cl.aromedelite.api.model.Usuario;
import cl.aromedelite.api.repository.PedidoRepository;
import cl.aromedelite.api.repository.ProductoRepository;
import cl.aromedelite.api.repository.UsuarioRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Prueba la lógica de negocio con repositorios simulados (Mockito)
class PedidoServiceTest {

    private PedidoRepository pedidos;
    private ProductoRepository productos;
    private UsuarioRepository usuarios;
    private PedidoService servicio;
    private Producto perfume;

    @BeforeEach
    void preparar() {
        pedidos = mock(PedidoRepository.class);
        productos = mock(ProductoRepository.class);
        usuarios = mock(UsuarioRepository.class);
        servicio = new PedidoService(pedidos, productos, usuarios);

        Usuario cliente = new Usuario("Cliente", "cliente@test.cl", "x", Rol.CLIENTE);
        when(usuarios.findByCorreo("cliente@test.cl")).thenReturn(Optional.of(cliente));

        perfume = new Producto();
        perfume.setNombre("Sauvage");
        perfume.setPrecio(89990);
        perfume.setPrecioOferta(79990);
        perfume.setStock(5);
        when(productos.findById(1L)).thenReturn(Optional.of(perfume));
        when(pedidos.save(any(Pedido.class))).thenAnswer(i -> i.getArgument(0));
    }

    @Test
    void crearPedidoDescuentaStockYUsaPrecioDeOferta() {
        PedidoDto pedido = servicio.crear("cliente@test.cl", List.of(new ItemSolicitud(1L, 2)));
        assertEquals(2 * 79990, pedido.total());
        assertEquals(3, perfume.getStock());
        assertEquals(EstadoPedido.PENDIENTE, pedido.estado());
    }

    @Test
    void sinStockSuficienteLanzaConflicto() {
        ApiException error = assertThrows(ApiException.class,
                () -> servicio.crear("cliente@test.cl", List.of(new ItemSolicitud(1L, 6))));
        assertEquals(409, error.getEstado().value());
        assertEquals(5, perfume.getStock());
    }

    @Test
    void productoInexistenteLanza404() {
        ApiException error = assertThrows(ApiException.class,
                () -> servicio.crear("cliente@test.cl", List.of(new ItemSolicitud(99L, 1))));
        assertEquals(404, error.getEstado().value());
    }

    @Test
    void cancelarPedidoReponeElStock() {
        Pedido entidad = new Pedido();
        entidad.setUsuario(usuarios.findByCorreo("cliente@test.cl").get());
        var item = new cl.aromedelite.api.model.ItemPedido();
        item.setPedido(entidad);
        item.setProducto(perfume);
        item.setCantidad(2);
        item.setPrecioUnitario(79990);
        entidad.getItems().add(item);
        perfume.setStock(3); // como si ya se hubieran descontado 2 unidades
        when(pedidos.findById(1L)).thenReturn(Optional.of(entidad));

        PedidoDto cancelado = servicio.cancelar(1L, "cliente@test.cl");
        assertEquals(EstadoPedido.CANCELADO, cancelado.estado());
        assertEquals(5, perfume.getStock());
    }

    @Test
    void noSePuedeCancelarDosVeces() {
        Pedido entidad = new Pedido();
        entidad.setUsuario(usuarios.findByCorreo("cliente@test.cl").get());
        entidad.setEstado(EstadoPedido.CANCELADO);
        when(pedidos.findById(1L)).thenReturn(Optional.of(entidad));
        assertThrows(ApiException.class, () -> servicio.cancelar(1L, "cliente@test.cl"));
    }
}
