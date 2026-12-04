package cl.aromedelite.api.security;

import cl.aromedelite.api.model.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

// Genera y verifica los tokens JWT (HS256). Hay dos tipos: "access" (corto) y "refresh" (largo).
@Service
public class JwtService {

    public static final String TIPO_ACCESS = "access";
    public static final String TIPO_REFRESH = "refresh";

    private final SecretKey clave;
    private final long accessMs;
    private final long refreshMs;

    public JwtService(
            @Value("${app.jwt.secret}") String secreto,
            @Value("${app.jwt.access-minutos}") long accessMinutos,
            @Value("${app.jwt.refresh-dias}") long refreshDias) {
        this.clave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
        this.accessMs = Duration.ofMinutes(accessMinutos).toMillis();
        this.refreshMs = Duration.ofDays(refreshDias).toMillis();
    }

    public String generarAccessToken(Usuario usuario) {
        return generar(usuario, TIPO_ACCESS, accessMs);
    }

    public String generarRefreshToken(Usuario usuario) {
        return generar(usuario, TIPO_REFRESH, refreshMs);
    }

    private String generar(Usuario usuario, String tipo, long duracionMs) {
        long ahora = System.currentTimeMillis();
        return Jwts.builder()
                .subject(usuario.getCorreo())
                .claim("rol", usuario.getRol().name())
                .claim("tipo", tipo)
                .issuedAt(new Date(ahora))
                .expiration(new Date(ahora + duracionMs))
                .signWith(clave)
                .compact();
    }

    // Lanza JwtException si la firma es inválida, el token expiró o está mal formado
    public Claims leer(String token) {
        return Jwts.parser().verifyWith(clave).build().parseSignedClaims(token).getPayload();
    }

    public boolean esDelTipo(Claims claims, String tipo) {
        return tipo.equals(claims.get("tipo", String.class));
    }

    public boolean esValido(String token, String tipo) {
        try {
            return esDelTipo(leer(token), tipo);
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }
}
