package com.ndr.biblioteca.dto;

import lombok.Builder;

@Builder
public record AutorResponseDTO(
        Long id,
        String nombre,
        String apellido,
        String nacionalidad
) {
}
