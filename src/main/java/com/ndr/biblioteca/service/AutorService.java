package com.ndr.biblioteca.service;

import com.ndr.biblioteca.dto.AutorRequestDTO;
import com.ndr.biblioteca.dto.AutorResponseDTO;
import com.ndr.biblioteca.entity.Autor;
import com.ndr.biblioteca.mapper.AutorMapper;
import com.ndr.biblioteca.repository.AutorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AutorService {

    private final AutorRepository autorRepository;
    private final AutorMapper autorMapper;

    public AutorService(AutorRepository autorRepository, AutorMapper autorMapper) {
        this.autorRepository = autorRepository;
        this.autorMapper = autorMapper;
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
                .orElseThrow(() -> new RuntimeException("Autor no encontrado"));
        return autorMapper.toDTO(autor);
    }

    @Transactional
    public AutorResponseDTO update(Long id, AutorRequestDTO autorRequestDTO){
        Autor autor =  autorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Autor no encontrado | ID : " +id));

        autor.setNombre(autorRequestDTO.nombre());
        autor.setApellido(autorRequestDTO.apellido());
        autor.setNacionalidad(autorRequestDTO.nacionalidad());
        Autor save = autorRepository.save(autor);
        return autorMapper.toDTO(save);

    }
    public void deleteById(Long id){
        if (!autorRepository.existsById(id)){
            throw new RuntimeException("Autor no encontrado");
        }
        autorRepository.deleteById(id);
    }
}
