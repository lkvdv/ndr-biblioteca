package com.ndr.biblioteca.dto;

import java.util.Set;

public record LibroRequestDTO(
        String titulo,
        String isbn,
        Integer anioPublicacion,
        Integer copiasTotales,
        Set<Long> autoresIds
) {
}
