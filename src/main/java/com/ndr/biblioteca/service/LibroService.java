package com.ndr.biblioteca.service;

import com.ndr.biblioteca.dto.LibroRequestDTO;
import com.ndr.biblioteca.dto.LibroResponseDTO;
import com.ndr.biblioteca.entity.Autor;
import com.ndr.biblioteca.entity.Libro;
import com.ndr.biblioteca.mapper.LibroMapper;
import com.ndr.biblioteca.repository.AutorRepository;
import com.ndr.biblioteca.repository.LibroRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LibroService {

    private final LibroRepository libroRepository;
    private final LibroMapper libroMapper;
    private final AutorRepository autorRepository;

    public LibroService(LibroRepository libroRepository, LibroMapper libroMapper, AutorRepository autorRepository) {
        this.libroRepository = libroRepository;
        this.libroMapper = libroMapper;
        this.autorRepository = autorRepository;
    }

    public LibroResponseDTO create (LibroRequestDTO requestDTO){

        if(libroRepository.existsByIsbn(requestDTO.isbn())){
            throw new RuntimeException("Ya existe un libro con este isbn");
        }
        List<Autor> autores = autorRepository.findAllById(requestDTO.autoresIds());
        if (autores.size() != requestDTO.autoresIds().size()){
            throw new RuntimeException("Uno o mas autores no existen");
        }
        Libro libro = libroMapper.toEntity(requestDTO);
        libro.getAutores().addAll(autores);
        Libro save = libroRepository.save(libro);
        return libroMapper.toDTO(save);
    }
    public List<LibroResponseDTO> findAll(){
        return libroRepository.findAll().stream()
                .map(libro -> libroMapper.toDTO(libro))
                .toList();
    }
    public LibroResponseDTO findById (Long id){
        Libro libro = libroRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Libro no encontrado"));
        return libroMapper.toDTO(libro);
    }
    //NO BORRAR DIRECTAMENTE EL LIBRE,  XQ PUEDE OCASIONAR PROBLEMAS EN EL PRESTAMO
    //MEJOR OPCION ES TENER UN ESTADO, ACTIVO O NO, FALTARIA IMPLEMENTAR
    //VALIDAR Q SI EL LIBRO TIENE ALGUN PRESTAMO NO SE PODRA DESACTIVARSE EL ESTADO DEL LIBRO
    public void deleteById (Long id){
        if (!libroRepository.existsById(id)){
            throw new RuntimeException("Libro no encontrado");
        }
        libroRepository.deleteById(id);
    }

}
