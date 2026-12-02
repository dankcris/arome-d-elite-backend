package cl.aromedelite.api.security;

import cl.aromedelite.api.repository.UsuarioRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

// En cada petición lee "Authorization: Bearer <token>", lo verifica y deja al usuario autenticado
@Component
public class JwtFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UsuarioRepository usuarios;

    public JwtFilter(JwtService jwtService, UsuarioRepository usuarios) {
        this.jwtService = jwtService;
        this.usuarios = usuarios;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain cadena)
            throws ServletException, IOException {
        String cabecera = request.getHeader("Authorization");
        if (cabecera != null && cabecera.startsWith("Bearer ")) {
            try {
                Claims claims = jwtService.leer(cabecera.substring(7));
                if (jwtService.esDelTipo(claims, JwtService.TIPO_ACCESS)) {
                    // el rol se toma de la base de datos, no del token, para que un cambio de rol sea inmediato
                    usuarios.findByCorreo(claims.getSubject()).ifPresent(usuario -> {
                        var autoridad = new SimpleGrantedAuthority("ROLE_" + usuario.getRol().name());
                        var autenticacion = new UsernamePasswordAuthenticationToken(
                                usuario.getCorreo(), null, List.of(autoridad));
                        SecurityContextHolder.getContext().setAuthentication(autenticacion);
                    });
                }
            } catch (JwtException | IllegalArgumentException e) {
                // token inválido o vencido: la petición sigue sin autenticar y Spring Security responde 401
                SecurityContextHolder.clearContext();
            }
        }
        cadena.doFilter(request, response);
    }
}
