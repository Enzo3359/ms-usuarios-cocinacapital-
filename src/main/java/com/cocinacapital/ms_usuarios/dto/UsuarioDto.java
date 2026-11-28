package com.cocinacapital.ms_usuarios.dto;

public record UsuarioDto(
        Long id,
        String nombre,
        String correo,
        String rol,
        String token
) {
}
