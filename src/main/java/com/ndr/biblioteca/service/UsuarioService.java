package com.ndr.biblioteca.service;

import com.ndr.biblioteca.dto.PrestamoResponseDTO;
import com.ndr.biblioteca.dto.UsuarioPatchDTO;
import com.ndr.biblioteca.dto.UsuarioRequestDTO;
import com.ndr.biblioteca.dto.UsuarioResponseDTO;
import com.ndr.biblioteca.entity.Usuario;
import com.ndr.biblioteca.enums.EstadoPrestamo;
import com.ndr.biblioteca.enums.Role;
import com.ndr.biblioteca.mapper.PrestamoMapper;
import com.ndr.biblioteca.mapper.UsuarioMapper;
import com.ndr.biblioteca.repository.PrestamoRepository;
import com.ndr.biblioteca.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioMapper  usuarioMapper;
    private final PrestamoRepository prestamoRepository;
    private final PrestamoMapper prestamoMapper;

    public UsuarioService(UsuarioRepository usuarioRepository, UsuarioMapper usuarioMapper, PrestamoRepository prestamoRepository, PrestamoMapper prestamoMapper) {
        this.usuarioRepository = usuarioRepository;
        this.usuarioMapper = usuarioMapper;
        this.prestamoRepository = prestamoRepository;
        this.prestamoMapper = prestamoMapper;
    }

    public UsuarioResponseDTO create (UsuarioRequestDTO requestDTO) {
        Usuario usuario = usuarioMapper.toEntity(requestDTO);
        usuario.setRole(Role.USER);
        usuario.setFechaRegistro(LocalDate.now());
        Usuario saved = usuarioRepository.save(usuario);
        return usuarioMapper.toDTO(saved);
    }
    public List<UsuarioResponseDTO> findAll() {
        return usuarioRepository.findByActivoTrue().stream()
                .map(usuario -> usuarioMapper.toDTO(usuario))
                .toList();
    }
    public UsuarioResponseDTO findById(Long id) {
        Usuario usuario = usuarioRepository.findByIdAndActivoTrue(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        return usuarioMapper.toDTO(usuario);
    }
    //actualizar usuario, prueba
    @Transactional
    public UsuarioResponseDTO updatePatch(Long id, UsuarioPatchDTO patchDTO) {
        Usuario usuario = usuarioRepository.findByIdAndActivoTrue(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con ID: " +id));
        usuario.setNombre(patchDTO.nombre());
        usuario.setEmail(patchDTO.email());
        Usuario saved = usuarioRepository.save(usuario);
        return usuarioMapper.toDTO(saved);
    }
    public List<PrestamoResponseDTO> listarPrestamos(Long id){
        Usuario usuario =  usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        if  (!usuario.isActivo()){
            throw new RuntimeException("Usuario no esta activo");
        }
        return prestamoRepository.findByUsuarioId(id).stream()
                .map(prestamos -> prestamoMapper.toResponseDTO(prestamos))
                .toList();
    }
    //eliminar con borrado logico
    @Transactional
    public void deleteById(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        if (!usuario.isActivo()){
            throw new RuntimeException("Usuario no esta activo");
        }
        if (prestamoRepository.existsByUsuarioIdAndEstadoPrestamo(id, EstadoPrestamo.ACTIVO)){
            throw new RuntimeException("No se puede desactivar a un usuario con prestamos activos");
        }
        usuario.setActivo(false);
    }
    @Transactional
    public void reactivar(Long id){
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        if  (usuario.isActivo()){
            throw new RuntimeException("El usuario esta activo");
        }
        usuario.setActivo(true);
    }
}
