package com.ndr.biblioteca.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PrestamoRequestDTO(

        @NotNull @Positive Long usuarioId,
        @NotNull @Positive Long libroId
) {

}
