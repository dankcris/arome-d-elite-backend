package cl.aromedelite.api.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cl.aromedelite.api.model.Rol;
import cl.aromedelite.api.model.Usuario;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    private static final String SECRETO = "clave-de-pruebas-clave-de-pruebas-1234567890";
    private final JwtService jwt = new JwtService(SECRETO, 30, 7);
    private final Usuario admin = new Usuario("Admin", "admin@test.cl", "x", Rol.ADMIN);

    @Test
    void accessTokenLlevaCorreoRolYTipo() {
        var claims = jwt.leer(jwt.generarAccessToken(admin));
        assertEquals("admin@test.cl", claims.getSubject());
        assertEquals("ADMIN", claims.get("rol", String.class));
        assertTrue(jwt.esDelTipo(claims, JwtService.TIPO_ACCESS));
    }

    @Test
    void refreshTokenNoSirveComoAccess() {
        String refresh = jwt.generarRefreshToken(admin);
        assertTrue(jwt.esValido(refresh, JwtService.TIPO_REFRESH));
        assertFalse(jwt.esValido(refresh, JwtService.TIPO_ACCESS));
    }

    @Test
    void tokenManipuladoSeRechaza() {
        String token = jwt.generarAccessToken(admin);
        String falso = token.substring(0, token.length() - 3) + "abc";
        assertThrows(JwtException.class, () -> jwt.leer(falso));
        assertFalse(jwt.esValido(falso, JwtService.TIPO_ACCESS));
    }

    @Test
    void tokenFirmadoConOtraClaveSeRechaza() {
        var otro = new JwtService("otra-clave-otra-clave-otra-clave-1234567890", 30, 7);
        assertFalse(jwt.esValido(otro.generarAccessToken(admin), JwtService.TIPO_ACCESS));
    }

    @Test
    void tokenVencidoSeRechaza() {
        var instantaneo = new JwtService(SECRETO, -1, 7);
        assertFalse(jwt.esValido(instantaneo.generarAccessToken(admin), JwtService.TIPO_ACCESS));
    }
}
