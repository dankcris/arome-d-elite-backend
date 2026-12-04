package cl.aromedelite.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ContactoRequest(
        @NotBlank String nombre,
        @NotBlank @Email String correo,
        @NotBlank @Size(max = 1000) String mensaje) {
}
