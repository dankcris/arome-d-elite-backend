package cl.aromedelite.api.controller;

import cl.aromedelite.api.dto.CambioEstado;
import cl.aromedelite.api.dto.PedidoDto;
import cl.aromedelite.api.dto.PedidoRequest;
import cl.aromedelite.api.service.PedidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pedidos")
@Tag(name = "Pedidos", description = "Compras de los clientes y administración de pedidos")
public class PedidoController {

    private final PedidoService servicio;

    public PedidoController(PedidoService servicio) {
        this.servicio = servicio;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crea un pedido con el carrito (usuario autenticado). Descuenta stock")
    public PedidoDto crear(@Valid @RequestBody PedidoRequest datos, Authentication autenticacion) {
        return servicio.crear(autenticacion.getName(), datos.items());
    }

    @GetMapping("/mis-pedidos")
    @Operation(summary = "Pedidos del usuario autenticado")
    public List<PedidoDto> misPedidos(Authentication autenticacion) {
        return servicio.misPedidos(autenticacion.getName());
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Todos los pedidos (ADMIN)")
    public List<PedidoDto> todos() {
        return servicio.todos();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalle de un pedido (dueño o ADMIN)")
    public PedidoDto buscar(@PathVariable Long id, Authentication autenticacion) {
        return servicio.buscar(id, autenticacion.getName());
    }

    @PutMapping("/{id}/cancelar")
    @Operation(summary = "Cancela un pedido y repone el stock (dueño si está pendiente, o ADMIN)")
    public PedidoDto cancelar(@PathVariable Long id, Authentication autenticacion) {
        return servicio.cancelar(id, autenticacion.getName());
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Cambia el estado de un pedido (ADMIN)")
    public PedidoDto cambiarEstado(@PathVariable Long id, @Valid @RequestBody CambioEstado datos) {
        return servicio.cambiarEstado(id, datos.estado());
    }
}
