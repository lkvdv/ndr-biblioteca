package com.ndr.biblioteca.dto;

public record UsuarioRequestDTO(
        String nombre,
        String email,
        String password
) {
}
