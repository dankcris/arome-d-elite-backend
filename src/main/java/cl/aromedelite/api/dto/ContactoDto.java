package cl.aromedelite.api.dto;

import java.time.LocalDateTime;

public record ContactoDto(Long id, String nombre, String correo, String mensaje, LocalDateTime fecha) {
}
