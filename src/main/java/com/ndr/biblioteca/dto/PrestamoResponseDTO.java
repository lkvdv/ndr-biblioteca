package com.ndr.biblioteca.dto;

import com.ndr.biblioteca.enums.EstadoPrestamo;
import lombok.Builder;

import java.time.LocalDate;

@Builder
public record PrestamoResponseDTO(
        Long id,
        Long usuarioId,
        String nombreUsuario,
        String tituloLibro,
        LocalDate fechaPrestamo,
        LocalDate fechaLimite,
        LocalDate fechaDevolucion,
        int renovaciones,
        EstadoPrestamo estado
) {
}
