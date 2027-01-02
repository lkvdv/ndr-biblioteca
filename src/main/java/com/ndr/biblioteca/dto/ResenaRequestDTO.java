package com.ndr.biblioteca.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ResenaRequestDTO(

        @NotNull
        @Min(value = 1, message = "La puntuacion minima es 1")
        @Max(value = 5, message = "La puntuacion maxima es 5")
        Integer puntuacion,

        @Size(max = 1000, message = "El comentario no puede superar los 1000 caracteres")
        String comentario,

        @NotNull(message = "El ID del libro es obligatorio")
        Long libroId,

        @NotNull(message = "El ID del usuario es obligatorio")
        Long usuarioId
) {
}
