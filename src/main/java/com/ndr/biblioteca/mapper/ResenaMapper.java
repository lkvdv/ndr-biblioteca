package com.ndr.biblioteca.mapper;

import org.springframework.stereotype.Component;

import com.ndr.biblioteca.dto.ResenaRequestDTO;
import com.ndr.biblioteca.dto.ResenaResponseDTO;
import com.ndr.biblioteca.entity.Resena;

@Component
public class ResenaMapper {

    public Resena toEntity(ResenaRequestDTO requestDTO){
        return Resena
                .builder()
                .puntuacion(requestDTO.puntuacion())
                .comentario(requestDTO.comentario())
                .build();
    }
    public ResenaResponseDTO toDTO(Resena resena){
        return ResenaResponseDTO
                .builder()
                .id(resena.getId())
                .puntuacion(resena.getPuntuacion())
                .comentario(resena.getComentario())
                .fechaCreacion(resena.getFechaCreacion())
                .libroTitulo(resena.getLibro().getTitulo())
                .usuarioNombre(resena.getUsuario().getNombre())
                .build();
    }
}
