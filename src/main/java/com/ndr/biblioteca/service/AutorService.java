package com.ndr.biblioteca.service;

import com.ndr.biblioteca.dto.AutorRequestDTO;
import com.ndr.biblioteca.dto.AutorResponseDTO;
import com.ndr.biblioteca.dto.LibroResponseDTO;
import com.ndr.biblioteca.entity.Autor;
import com.ndr.biblioteca.exception.BusinessException;
import com.ndr.biblioteca.exception.ResourceNotFoundException;
import com.ndr.biblioteca.mapper.AutorMapper;
import com.ndr.biblioteca.mapper.LibroMapper;
import com.ndr.biblioteca.repository.AutorRepository;
import com.ndr.biblioteca.repository.LibroRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AutorService {

    private final AutorRepository autorRepository;
    private final AutorMapper autorMapper;
    private final LibroRepository libroRepository;
    private final LibroMapper libroMapper;

    public AutorService(AutorRepository autorRepository, AutorMapper autorMapper, LibroRepository libroRepository, LibroMapper libroMapper) {
        this.autorRepository = autorRepository;
        this.autorMapper = autorMapper;
        this.libroRepository = libroRepository;
        this.libroMapper = libroMapper;
    }

    public AutorResponseDTO create(AutorRequestDTO autorRequestDTO) {
        Autor autor = autorMapper.toEntity(autorRequestDTO);
        Autor save = autorRepository.save(autor);
        return autorMapper.toDTO(save);
    }
    public List<AutorResponseDTO> findAll(){
        return autorRepository.findAll().stream()
                .map(autor -> autorMapper.toDTO(autor))
                .toList();
    }
    public AutorResponseDTO findById(Long id){
        Autor autor = autorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Autor no encontrado"));
        return autorMapper.toDTO(autor);
    }

    @Transactional
    public AutorResponseDTO update(Long id, AutorRequestDTO autorRequestDTO){
        Autor autor =  autorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Autor no encontrado | ID : " +id));

        autor.setNombre(autorRequestDTO.nombre());
        autor.setApellido(autorRequestDTO.apellido());
        autor.setNacionalidad(autorRequestDTO.nacionalidad());
        Autor save = autorRepository.save(autor);
        return autorMapper.toDTO(save);

    }
    //borrar en caso no tenga libros asignados, falta aplicar
    public void deleteById(Long id){
        if (!autorRepository.existsById(id)){
            throw new ResourceNotFoundException("Autor no encontrado | ID : " +id);
        }
        if (libroRepository.existsByAutoresId(id)){
            throw new BusinessException("No se puede eliminar un autor que tiene libros asociados");
        }
        autorRepository.deleteById(id);
    }
    public List<AutorResponseDTO> buscarPorNombre(String texto){
        return autorRepository.buscarPorNombre(texto).stream()
                .map(autores -> autorMapper.toDTO(autores))
                .toList();
    }
    public List<LibroResponseDTO> findLibroByAutor(Long id){
        if (!autorRepository.existsById(id)){
            throw  new ResourceNotFoundException("Autor no encontrado | ID : " +id);
        }

        return libroRepository.findByAutoresIdAndActivoTrue(id).stream()
                .map(libros -> libroMapper.toDTO(libros))
                .toList();
    }
}
