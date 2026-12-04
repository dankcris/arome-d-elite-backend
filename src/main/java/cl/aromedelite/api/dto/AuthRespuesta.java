package cl.aromedelite.api.dto;

public record AuthRespuesta(String accessToken, String refreshToken, UsuarioDto usuario) {
}
