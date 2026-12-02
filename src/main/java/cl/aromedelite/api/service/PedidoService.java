package cl.aromedelite.api.service;

import cl.aromedelite.api.dto.ItemPedidoDto;
import cl.aromedelite.api.dto.ItemSolicitud;
import cl.aromedelite.api.dto.PedidoDto;
import cl.aromedelite.api.exception.ApiException;
import cl.aromedelite.api.model.EstadoPedido;
import cl.aromedelite.api.model.ItemPedido;
import cl.aromedelite.api.model.Pedido;
import cl.aromedelite.api.model.Producto;
import cl.aromedelite.api.model.Rol;
import cl.aromedelite.api.model.Usuario;
import cl.aromedelite.api.repository.PedidoRepository;
import cl.aromedelite.api.repository.ProductoRepository;
import cl.aromedelite.api.repository.UsuarioRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Lógica de negocio de la tienda: validar stock, descontar stock, calcular total y reponer stock al cancelar
@Service
public class PedidoService {

    private final PedidoRepository pedidos;
    private final ProductoRepository productos;
    private final UsuarioRepository usuarios;

    public PedidoService(PedidoRepository pedidos, ProductoRepository productos, UsuarioRepository usuarios) {
        this.pedidos = pedidos;
        this.productos = productos;
        this.usuarios = usuarios;
    }

    public static int precioActual(Producto p) {
        return p.getPrecioOferta() != null ? p.getPrecioOferta() : p.getPrecio();
    }

    public static PedidoDto aDto(Pedido p) {
        List<ItemPedidoDto> items = p.getItems().stream()
                .map(i -> new ItemPedidoDto(i.getProducto().getId(), i.getProducto().getNombre(),
                        i.getPrecioUnitario(), i.getCantidad(), i.getPrecioUnitario() * i.getCantidad()))
                .toList();
        return new PedidoDto(p.getId(), p.getFecha(), p.getEstado(), p.getTotal(), p.getUsuario().getCorreo(), items);
    }

    @Transactional
    public PedidoDto crear(String correo, List<ItemSolicitud> solicitud) {
        Usuario usuario = usuarios.findByCorreo(correo)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Usuario no existe"));
        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        int total = 0;
        for (ItemSolicitud s : solicitud) {
            Producto producto = productos.findById(s.productoId())
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Producto " + s.productoId() + " no existe"));
            if (producto.getStock() < s.cantidad()) {
                throw new ApiException(HttpStatus.CONFLICT,
                        "Stock insuficiente de " + producto.getNombre() + " (disponible: " + producto.getStock() + ")");
            }
            producto.setStock(producto.getStock() - s.cantidad());
            ItemPedido item = new ItemPedido();
            item.setPedido(pedido);
            item.setProducto(producto);
            item.setCantidad(s.cantidad());
            item.setPrecioUnitario(precioActual(producto)); // se congela el precio al momento de comprar
            pedido.getItems().add(item);
            total += item.getPrecioUnitario() * item.getCantidad();
        }
        pedido.setTotal(total);
        return aDto(pedidos.save(pedido));
    }

    @Transactional(readOnly = true)
    public List<PedidoDto> misPedidos(String correo) {
        return pedidos.findByUsuarioCorreoOrderByFechaDesc(correo).stream().map(PedidoService::aDto).toList();
    }

    @Transactional(readOnly = true)
    public List<PedidoDto> todos() {
        return pedidos.findAllByOrderByFechaDesc().stream().map(PedidoService::aDto).toList();
    }

    @Transactional(readOnly = true)
    public PedidoDto buscar(Long id, String correo) {
        Pedido pedido = obtener(id);
        verificarDueno(pedido, correo);
        return aDto(pedido);
    }

    // El cliente solo puede cancelar sus pedidos PENDIENTES; el ADMIN puede cambiar cualquier estado
    @Transactional
    public PedidoDto cancelar(Long id, String correo) {
        Pedido pedido = obtener(id);
        verificarDueno(pedido, correo);
        Usuario quien = usuarios.findByCorreo(correo).orElseThrow();
        if (quien.getRol() != Rol.ADMIN && pedido.getEstado() != EstadoPedido.PENDIENTE) {
            throw new ApiException(HttpStatus.CONFLICT, "Solo se pueden cancelar pedidos pendientes");
        }
        return aDto(cambiar(pedido, EstadoPedido.CANCELADO));
    }

    @Transactional
    public PedidoDto cambiarEstado(Long id, EstadoPedido nuevo) {
        return aDto(cambiar(obtener(id), nuevo));
    }

    private Pedido cambiar(Pedido pedido, EstadoPedido nuevo) {
        if (pedido.getEstado() == EstadoPedido.CANCELADO) {
            throw new ApiException(HttpStatus.CONFLICT, "El pedido ya está cancelado");
        }
        if (nuevo == EstadoPedido.CANCELADO) {
            for (ItemPedido item : pedido.getItems()) {
                Producto producto = item.getProducto();
                producto.setStock(producto.getStock() + item.getCantidad()); // se repone el stock
            }
        }
        pedido.setEstado(nuevo);
        return pedidos.save(pedido);
    }

    private Pedido obtener(Long id) {
        return pedidos.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Pedido no encontrado"));
    }

    private void verificarDueno(Pedido pedido, String correo) {
        boolean esDueno = pedido.getUsuario().getCorreo().equals(correo);
        boolean esAdmin = usuarios.findByCorreo(correo).map(u -> u.getRol() == Rol.ADMIN).orElse(false);
        if (!esDueno && !esAdmin) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Este pedido no es tuyo");
        }
    }
}
