package com.ndr.biblioteca.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UsuarioRequestDTO(

        @NotBlank @Size (min = 3, max = 100) String nombre,
        @NotBlank @Email @Size(min = 3, max = 100) String email,
        @NotBlank @Size(min = 8, max = 72) String password
) {
}
