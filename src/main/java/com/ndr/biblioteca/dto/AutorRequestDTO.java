package com.ndr.biblioteca.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AutorRequestDTO(

        @NotBlank @Size(max = 100)
        String nombre,

        @NotBlank @Size(max = 100)
        String apellido,

        @NotBlank @Size(max = 50)
        String nacionalidad
) {
}
