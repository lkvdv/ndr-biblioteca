package com.ndr.biblioteca.mapper;

import com.ndr.biblioteca.dto.UsuarioRequestDTO;
import com.ndr.biblioteca.dto.UsuarioResponseDTO;
import com.ndr.biblioteca.entity.Usuario;
import org.springframework.stereotype.Component;

@Component
public class UsuarioMapper {

    public Usuario toEntity(UsuarioRequestDTO requestDTO){
        return Usuario.builder()
                .nombre(requestDTO.nombre())
                .email(requestDTO.email())
                .password(requestDTO.password())
                .build();
    }
    public UsuarioResponseDTO toDTO(Usuario usuario){
        return UsuarioResponseDTO.builder()
                .id(usuario.getId())
                .nombre(usuario.getNombre())
                .email(usuario.getEmail())
                .role(usuario.getRole())
                .fechaRegistro(usuario.getFechaRegistro())
                .build();
    }


}
