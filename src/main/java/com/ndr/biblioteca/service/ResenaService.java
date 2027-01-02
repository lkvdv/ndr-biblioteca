package com.ndr.biblioteca.service;

import com.ndr.biblioteca.dto.*;
import com.ndr.biblioteca.entity.Libro;
import com.ndr.biblioteca.entity.Resena;
import com.ndr.biblioteca.entity.Usuario;
import com.ndr.biblioteca.exception.BusinessException;
import com.ndr.biblioteca.exception.DuplicateResourceException;
import com.ndr.biblioteca.exception.ResourceNotFoundException;
import com.ndr.biblioteca.mapper.ResenaMapper;
import com.ndr.biblioteca.repository.LibroRepository;
import com.ndr.biblioteca.repository.ResenaRepository;
import com.ndr.biblioteca.repository.UsuarioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;

@Service
public class ResenaService {

    private final ResenaRepository resenaRepository;
    private final ResenaMapper resenaMapper;
    private final LibroRepository libroRepository;
    private final UsuarioRepository usuarioRepository;

    public ResenaService(ResenaRepository resenaRepository, ResenaMapper resenaMapper, LibroRepository libroRepository, UsuarioRepository usuarioRepository) {
        this.resenaRepository = resenaRepository;
        this.resenaMapper = resenaMapper;
        this.libroRepository = libroRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public ResenaResponseDTO create (ResenaRequestDTO requestDTO){

        Libro libro = libroRepository.findByIdAndActivoTrue(requestDTO.libroId())
                .orElseThrow(() -> new ResourceNotFoundException("Libro no encontrado o inactivo"));
        Usuario usuario = usuarioRepository.findByIdAndActivoTrue(requestDTO.usuarioId())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado o inactivo"));

        if (resenaRepository.existsByLibroIdAndUsuarioId(libro.getId(), usuario.getId())) {
            throw new DuplicateResourceException("Ya has dejado una reseña para este libro");
        }

        Resena resena = Resena.builder()
                .puntuacion(requestDTO.puntuacion())
                .comentario(requestDTO.comentario())
                .fechaCreacion(LocalDateTime.now())
                .libro(libro)
                .usuario(usuario)
                .build();

        Resena saved = resenaRepository.save(resena);
        return resenaMapper.toDTO(saved);
    }
    @Transactional(readOnly = true)
    public Page<ResenaResponseDTO> buscarPorTituloLibro (@RequestParam String titulo, Pageable pageable){
        return resenaRepository.buscarPorTituloLibro(titulo, pageable)
                .map(resenaMapper::toDTO);
    }
    @Transactional
    public ResenaResponseDTO update (Long resenaId, ResenaUpdateDTO updateDTO, Long usuarioId){
        Resena resena = resenaRepository.findById(resenaId)
                .orElseThrow(() -> new ResourceNotFoundException("Resena no encontrada"));

        //validamos que quien edita la resena sea el mismo quien la escribio
        if  (!resena.getUsuario().getId().equals(usuarioId)){
            throw new BusinessException("No tienes permiso para editar esta resena");
        }
        resena.setPuntuacion(updateDTO.puntuacion());
        resena.setComentario(updateDTO.comentario());
        Resena actualizada = resenaRepository.save(resena);
        return resenaMapper.toDTO(actualizada);
    }
    public void deleteResena (Long id, Long usuarioId){
        Resena resena = resenaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resena no encontrada"));

        if (!resena.getUsuario().getId().equals(usuarioId)){
            throw new BusinessException("No tienes permiso para eliminar esta resena");
        }
        resenaRepository.delete(resena);
    }
    @Transactional(readOnly = true)
    public LibroCalificacionDTO obtenerCalificacionPorLibro(Long libroId) {
        if (!libroRepository.existsByIdAndActivoTrue(libroId)) {
            throw new ResourceNotFoundException("Libro no encontrado o inactivo");
        }

        Double promedio = resenaRepository.obtenerPromedioPorLibro(libroId);
        long total = resenaRepository.countByLibroId(libroId);

        // Opcional: redondear a 1 decimal (ej. 4.6666 -> 4.7)
        double promedioRedondeado = Math.round(promedio * 10.0) / 10.0;

        return new LibroCalificacionDTO(libroId, promedioRedondeado, total);
    }
}
