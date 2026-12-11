package com.ndr.biblioteca.mapper;

import com.ndr.biblioteca.dto.PrestamoResponseDTO;
import com.ndr.biblioteca.entity.Prestamo;
import org.springframework.stereotype.Component;

@Component
public class PrestamoMapper {

    public PrestamoResponseDTO toResponseDTO(Prestamo prestamo) {
        return PrestamoResponseDTO.builder()
                .id(prestamo.getId())
                .nombreUsuario(prestamo.getUsuario().getNombre())
                .tituloLibro(prestamo.getLibro().getTitulo())
                .fechaPrestamo(prestamo.getFechaPrestamo())
                .fechaLimite(prestamo.getFechaLimite())
                .fechaDevolucion(prestamo.getFechaDevolucion())
                .estado(prestamo.getEstadoPrestamo())
                .build();
    }
}
