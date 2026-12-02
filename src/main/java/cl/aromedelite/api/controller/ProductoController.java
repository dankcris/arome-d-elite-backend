package cl.aromedelite.api.controller;

import cl.aromedelite.api.dto.ProductoDto;
import cl.aromedelite.api.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/productos")
@Tag(name = "Productos", description = "CRUD del catálogo. Leer es público; crear, editar y eliminar solo ADMIN")
public class ProductoController {

    private final ProductoService servicio;

    public ProductoController(ProductoService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @Operation(summary = "Lista todos los productos (público)")
    public List<ProductoDto> listar() {
        return servicio.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca un producto por id (público)")
    public ProductoDto buscar(@PathVariable Long id) {
        return servicio.buscar(id);
    }

    @GetMapping("/slug/{slug}")
    @Operation(summary = "Busca un producto por slug (público)")
    public ProductoDto buscarPorSlug(@PathVariable String slug) {
        return servicio.buscarPorSlug(slug);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Crea un producto (ADMIN)")
    public ProductoDto crear(@Valid @RequestBody ProductoDto datos) {
        return servicio.crear(datos);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualiza un producto (ADMIN)")
    public ProductoDto actualizar(@PathVariable Long id, @Valid @RequestBody ProductoDto datos) {
        return servicio.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Elimina un producto (ADMIN)")
    public void eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
    }
}
