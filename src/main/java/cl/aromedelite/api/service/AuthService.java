package cl.aromedelite.api.service;

import cl.aromedelite.api.dto.AuthRespuesta;
import cl.aromedelite.api.dto.LoginRequest;
import cl.aromedelite.api.dto.RegistroRequest;
import cl.aromedelite.api.dto.UsuarioDto;
import cl.aromedelite.api.exception.ApiException;
import cl.aromedelite.api.model.Rol;
import cl.aromedelite.api.model.Usuario;
import cl.aromedelite.api.repository.UsuarioRepository;
import cl.aromedelite.api.security.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UsuarioRepository usuarios, PasswordEncoder encoder, JwtService jwt) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    public static UsuarioDto aDto(Usuario u) {
        return new UsuarioDto(u.getId(), u.getNombre(), u.getCorreo(), u.getRol());
    }

    private AuthRespuesta respuesta(Usuario u) {
        return new AuthRespuesta(jwt.generarAccessToken(u), jwt.generarRefreshToken(u), aDto(u));
    }

    // El rol nunca viene en la petición: todo registro público queda como CLIENTE
    public AuthRespuesta registrar(RegistroRequest datos) {
        String correo = datos.correo().trim().toLowerCase();
        if (usuarios.existsByCorreo(correo)) {
            throw new ApiException(HttpStatus.CONFLICT, "Ya existe una cuenta con ese correo");
        }
        Usuario nuevo = new Usuario(datos.nombre().trim(), correo, encoder.encode(datos.password()), Rol.CLIENTE);
        return respuesta(usuarios.save(nuevo));
    }

    public AuthRespuesta login(LoginRequest datos) {
        String correo = datos.correo().trim().toLowerCase();
        Usuario usuario = usuarios.findByCorreo(correo)
                .filter(u -> encoder.matches(datos.password(), u.getPassword()))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos"));
        return respuesta(usuario);
    }

    // Renovación: se verifica el refresh token y se entrega un par nuevo (el refresh anterior deja de usarse)
    public AuthRespuesta renovar(String refreshToken) {
        try {
            Claims claims = jwt.leer(refreshToken);
            if (!jwt.esDelTipo(claims, JwtService.TIPO_REFRESH)) {
                throw new ApiException(HttpStatus.UNAUTHORIZED, "Token inválido");
            }
            Usuario usuario = usuarios.findByCorreo(claims.getSubject())
                    .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Usuario no existe"));
            return respuesta(usuario);
        } catch (JwtException | IllegalArgumentException e) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "La sesión expiró, inicia sesión nuevamente");
        }
    }

    public UsuarioDto perfil(String correo) {
        return usuarios.findByCorreo(correo)
                .map(AuthService::aDto)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Usuario no existe"));
    }
}
