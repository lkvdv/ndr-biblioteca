package com.ndr.biblioteca.dto;

import lombok.Builder;

import java.util.List;
import java.util.Set;

@Builder
public record LibroResponseDTO(
        Long id,
        String titulo,
        String isbn,
        Integer anioPublicacion,
        Integer copiasTotales,
        Integer copiasDisponibles,
        List<String> autores,
        String sinopsis

) {
}
