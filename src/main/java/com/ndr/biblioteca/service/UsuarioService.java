package com.ndr.biblioteca.service;

import com.ndr.biblioteca.dto.UsuarioPatchDTO;
import com.ndr.biblioteca.dto.UsuarioRequestDTO;
import com.ndr.biblioteca.dto.UsuarioResponseDTO;
import com.ndr.biblioteca.entity.Usuario;
import com.ndr.biblioteca.enums.Role;
import com.ndr.biblioteca.mapper.UsuarioMapper;
import com.ndr.biblioteca.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioMapper  usuarioMapper;

    public UsuarioService(UsuarioRepository usuarioRepository, UsuarioMapper usuarioMapper) {
        this.usuarioRepository = usuarioRepository;
        this.usuarioMapper = usuarioMapper;
    }

    public UsuarioResponseDTO create (UsuarioRequestDTO requestDTO) {
        Usuario usuario = usuarioMapper.toEntity(requestDTO);
        usuario.setRole(Role.USER);
        usuario.setFechaRegistro(LocalDate.now());
        Usuario saved = usuarioRepository.save(usuario);
        return usuarioMapper.toDTO(saved);
    }
    public List<UsuarioResponseDTO> findAll() {
        return usuarioRepository.findAll().stream()
                .map(usuario -> usuarioMapper.toDTO(usuario))
                .toList();
    }
    public UsuarioResponseDTO findById(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        return usuarioMapper.toDTO(usuario);
    }
    //actualizar usuario, prueba
    @Transactional
    public UsuarioResponseDTO updatePatch(Long id, UsuarioPatchDTO patchDTO) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con ID: " +id));
        usuario.setNombre(patchDTO.nombre());
        usuario.setEmail(patchDTO.email());
        Usuario saved = usuarioRepository.save(usuario);
        return usuarioMapper.toDTO(saved);
    }
    //eliminar con borrado logico
    public void deleteById(Long id) {
        if (!usuarioRepository.existsById(id)) {
            throw new RuntimeException("Usuario no encontrado");
        }
        usuarioRepository.deleteById(id);
    }
}
