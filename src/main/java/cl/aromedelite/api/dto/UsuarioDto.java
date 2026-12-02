package cl.aromedelite.api.dto;

import cl.aromedelite.api.model.Rol;

public record UsuarioDto(Long id, String nombre, String correo, Rol rol) {
}
