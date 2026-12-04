package cl.aromedelite.api.controller;

import cl.aromedelite.api.dto.ContactoDto;
import cl.aromedelite.api.dto.ContactoRequest;
import cl.aromedelite.api.exception.ApiException;
import cl.aromedelite.api.model.Contacto;
import cl.aromedelite.api.repository.ContactoRepository;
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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/contactos")
@Tag(name = "Contacto", description = "Mensajes del formulario de contacto. Enviar es público; leer y borrar solo ADMIN")
public class ContactoController {

    private final ContactoRepository repo;

    public ContactoController(ContactoRepository repo) {
        this.repo = repo;
    }

    private static ContactoDto aDto(Contacto c) {
        return new ContactoDto(c.getId(), c.getNombre(), c.getCorreo(), c.getMensaje(), c.getFecha());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Envía un mensaje de contacto (público)")
    public ContactoDto crear(@Valid @RequestBody ContactoRequest datos) {
        Contacto c = new Contacto();
        c.setNombre(datos.nombre().trim());
        c.setCorreo(datos.correo().trim());
        c.setMensaje(datos.mensaje().trim());
        return aDto(repo.save(c));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Lista los mensajes recibidos (ADMIN)")
    public List<ContactoDto> listar() {
        return repo.findAllByOrderByFechaDesc().stream().map(ContactoController::aDto).toList();
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Elimina un mensaje (ADMIN)")
    public void eliminar(@PathVariable Long id) {
        if (!repo.existsById(id)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Mensaje no encontrado");
        }
        repo.deleteById(id);
    }
}
