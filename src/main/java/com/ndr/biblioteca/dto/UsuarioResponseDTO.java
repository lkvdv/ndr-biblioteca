package com.ndr.biblioteca.dto;

import com.ndr.biblioteca.enums.Role;
import lombok.Builder;

import java.time.LocalDate;

@Builder
public record UsuarioResponseDTO(
        Long id,
        String nombre,
        String email,
        Role role,
        LocalDate fechaRegistro

){
}
