package cl.aromedelite.api.controller;

import cl.aromedelite.api.dto.CambioRol;
import cl.aromedelite.api.dto.UsuarioDto;
import cl.aromedelite.api.exception.ApiException;
import cl.aromedelite.api.model.Usuario;
import cl.aromedelite.api.repository.PedidoRepository;
import cl.aromedelite.api.repository.UsuarioRepository;
import cl.aromedelite.api.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/usuarios")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Usuarios", description = "Administración de usuarios (solo ADMIN)")
public class UsuarioController {

    private final UsuarioRepository usuarios;
    private final PedidoRepository pedidos;

    public UsuarioController(UsuarioRepository usuarios, PedidoRepository pedidos) {
        this.usuarios = usuarios;
        this.pedidos = pedidos;
    }

    @GetMapping
    @Operation(summary = "Lista los usuarios")
    public List<UsuarioDto> listar() {
        return usuarios.findAll().stream().map(AuthService::aDto).toList();
    }

    @PutMapping("/{id}/rol")
    @Operation(summary = "Cambia el rol de un usuario")
    public UsuarioDto cambiarRol(@PathVariable Long id, @Valid @RequestBody CambioRol datos, Authentication autenticacion) {
        Usuario usuario = usuarios.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        if (usuario.getCorreo().equals(autenticacion.getName())) {
            throw new ApiException(HttpStatus.CONFLICT, "No puedes cambiar tu propio rol");
        }
        usuario.setRol(datos.rol());
        return AuthService.aDto(usuarios.save(usuario));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Elimina un usuario sin pedidos")
    public void eliminar(@PathVariable Long id, Authentication autenticacion) {
        Usuario usuario = usuarios.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        if (usuario.getCorreo().equals(autenticacion.getName())) {
            throw new ApiException(HttpStatus.CONFLICT, "No puedes eliminar tu propia cuenta");
        }
        if (pedidos.existsByUsuarioId(id)) {
            throw new ApiException(HttpStatus.CONFLICT, "El usuario tiene pedidos y no se puede eliminar");
        }
        usuarios.delete(usuario);
    }
}
