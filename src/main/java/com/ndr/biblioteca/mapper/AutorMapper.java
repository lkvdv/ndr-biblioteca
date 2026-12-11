package com.ndr.biblioteca.mapper;

import com.ndr.biblioteca.dto.AutorRequestDTO;
import com.ndr.biblioteca.dto.AutorResponseDTO;
import com.ndr.biblioteca.entity.Autor;
import org.springframework.stereotype.Component;

@Component
public class AutorMapper {

    public Autor toEntity(AutorRequestDTO requestDTO){
        return Autor.builder()
                .nombre(requestDTO.nombre())
                .apellido(requestDTO.apellido())
                .nacionalidad(requestDTO.nacionalidad())
                .build();
    }
    public AutorResponseDTO toDTO(Autor autor){
        return AutorResponseDTO.builder()
                .id(autor.getId())
                .nombre(autor.getNombre())
                .apellido(autor.getApellido())
                .nacionalidad(autor.getNacionalidad())
                .build();
    }
}
