package com.ndr.biblioteca.dto;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record ResenaResponseDTO(
        Long id,
        Integer puntuacion,
        String comentario,
        LocalDateTime fechaCreacion,
        String libroTitulo,
        String usuarioNombre
) {
}
