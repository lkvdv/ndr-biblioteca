package com.ndr.biblioteca.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record LibroPatchDTO(

        @Size(min = 1, max = 200)
        String titulo,

        @Size(min = 1, max = 20)
        String isbn,

        @Positive
        Integer anioPublicacion,

        @Positive
        Integer copiasTotales,

        @Size(min = 1)
        Set<Long> autoresIds
) {
}
