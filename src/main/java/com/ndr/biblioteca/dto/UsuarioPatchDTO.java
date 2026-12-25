package com.ndr.biblioteca.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record UsuarioPatchDTO(

        @Size(min=3, max=100)
        String nombre,

        @Email @Size(min=3, max=100)
        String email
) {
}
