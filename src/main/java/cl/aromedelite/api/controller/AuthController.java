package cl.aromedelite.api.controller;

import cl.aromedelite.api.dto.AuthRespuesta;
import cl.aromedelite.api.dto.LoginRequest;
import cl.aromedelite.api.dto.RefreshRequest;
import cl.aromedelite.api.dto.RegistroRequest;
import cl.aromedelite.api.dto.UsuarioDto;
import cl.aromedelite.api.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticación", description = "Registro, login, renovación de token y perfil")
public class AuthController {

    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crea una cuenta CLIENTE y devuelve los tokens")
    public AuthRespuesta registro(@Valid @RequestBody RegistroRequest datos) {
        return auth.registrar(datos);
    }

    @PostMapping("/login")
    @Operation(summary = "Inicia sesión y devuelve accessToken + refreshToken")
    public AuthRespuesta login(@Valid @RequestBody LoginRequest datos) {
        return auth.login(datos);
    }

    @PostMapping("/refresh")
    @Operation(summary = "Renueva los tokens usando el refreshToken")
    public AuthRespuesta refresh(@Valid @RequestBody RefreshRequest datos) {
        return auth.renovar(datos.refreshToken());
    }

    @GetMapping("/me")
    @Operation(summary = "Datos del usuario autenticado")
    public UsuarioDto me(Authentication autenticacion) {
        if (autenticacion == null || !autenticacion.isAuthenticated() || autenticacion.getName() == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token inválido o no autenticado");
        }
        return auth.perfil(autenticacion.getName());
    }
}
