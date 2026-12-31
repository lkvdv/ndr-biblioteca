package com.ndr.biblioteca.mapper;

import com.ndr.biblioteca.dto.LibroRequestDTO;
import com.ndr.biblioteca.dto.LibroResponseDTO;
import com.ndr.biblioteca.entity.Libro;
import org.springframework.stereotype.Component;

@Component
public class LibroMapper {

    public Libro toEntity(LibroRequestDTO requestDTO){
        return Libro.builder()
                .titulo(requestDTO.titulo())
                .isbn(requestDTO.isbn())
                .anioPublicacion(requestDTO.anioPublicacion())
                .copiasTotales(requestDTO.copiasTotales())
                .copiasDisponibles(requestDTO.copiasTotales())
                .sinopsis(requestDTO.sinopsis())
                .build();
    }
    public LibroResponseDTO toDTO(Libro libro){
        return LibroResponseDTO.builder()
                .id(libro.getId())
                .titulo(libro.getTitulo())
                .isbn(libro.getIsbn())
                .anioPublicacion(libro.getAnioPublicacion())
                .copiasTotales(libro.getCopiasTotales())
                .copiasDisponibles(libro.getCopiasDisponibles())
                .sinopsis(libro.getSinopsis())
                .autores(libro.getAutores().stream()
                        .map(autor -> autor.getNombre() + " " + autor.getApellido())
                        .toList())
                .build();
    }
}
