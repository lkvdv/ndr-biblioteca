package com.ndr.biblioteca.service;

import com.ndr.biblioteca.dto.LibroPatchDTO;
import com.ndr.biblioteca.dto.LibroRequestDTO;
import com.ndr.biblioteca.dto.LibroResponseDTO;
import com.ndr.biblioteca.entity.Autor;
import com.ndr.biblioteca.entity.Libro;
import com.ndr.biblioteca.mapper.LibroMapper;
import com.ndr.biblioteca.repository.AutorRepository;
import com.ndr.biblioteca.repository.LibroRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    @Transactional
    public LibroResponseDTO updatePatch(Long id, LibroPatchDTO patchDTO){
        Libro libro = libroRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Libro no encontrado"));

        if (patchDTO.titulo() != null){
            libro.setTitulo(patchDTO.titulo());
        }
        if (patchDTO.isbn() != null){
            if (libroRepository.existsByIsbnAndIdNot(patchDTO.isbn(), id)){
                throw new RuntimeException("Ya existe un libro con este isbn");
            }
            libro.setIsbn(patchDTO.isbn());
        }
        if (patchDTO.anioPublicacion() != null){
            libro.setAnioPublicacion(patchDTO.anioPublicacion());
        }
        if (patchDTO.copiasTotales() != null){
            int prestados = libro.getCopiasTotales() - libro.getCopiasDisponibles();
            if  (patchDTO.copiasTotales() < prestados){
                throw new RuntimeException("Las copias totales no pueden ser menos a las prestadas: " +prestados + " prestadas");
            }
            libro.setCopiasTotales(patchDTO.copiasTotales());
            libro.setCopiasDisponibles(patchDTO.copiasTotales() - prestados);
        }
        if (patchDTO.autoresIds() != null){
            if (patchDTO.autoresIds().isEmpty()){
                throw new RuntimeException("El libro necesita al menos un autor");
            }
            List<Autor> autores = autorRepository.findAllById(patchDTO.autoresIds());
            if (autores.size() != patchDTO.autoresIds().size()){
                throw new RuntimeException("Uno o mas autores no existen");
            }
            libro.getAutores().clear();
            libro.getAutores().addAll(autores);
        }
        Libro saved = libroRepository.save(libro);
        return libroMapper.toDTO(saved);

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
