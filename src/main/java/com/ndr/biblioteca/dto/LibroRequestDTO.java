package com.ndr.biblioteca.dto;

import jakarta.validation.constraints.*;

import java.util.Set;

public record LibroRequestDTO(

        @NotBlank @Size(max = 200)
        String titulo,

        @NotBlank @Size(max = 20)
        String isbn,

        @NotNull @Positive
        Integer anioPublicacion,

        @NotNull @Positive
        Integer copiasTotales,

        @NotEmpty
        Set<Long> autoresIds,

        @Size(max = 1000)
        String sinopsis
) {
}
