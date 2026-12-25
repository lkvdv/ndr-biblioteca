package com.ndr.biblioteca.service;

import com.ndr.biblioteca.dto.LibroPatchDTO;
import com.ndr.biblioteca.dto.LibroRequestDTO;
import com.ndr.biblioteca.dto.LibroResponseDTO;
import com.ndr.biblioteca.entity.Autor;
import com.ndr.biblioteca.entity.Libro;
import com.ndr.biblioteca.enums.EstadoPrestamo;
import com.ndr.biblioteca.exception.BusinessException;
import com.ndr.biblioteca.exception.DuplicateResourceException;
import com.ndr.biblioteca.exception.ResourceNotFoundException;
import com.ndr.biblioteca.mapper.LibroMapper;
import com.ndr.biblioteca.repository.AutorRepository;
import com.ndr.biblioteca.repository.LibroRepository;
import com.ndr.biblioteca.repository.PrestamoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LibroService {

    private final LibroRepository libroRepository;
    private final LibroMapper libroMapper;
    private final AutorRepository autorRepository;
    private final PrestamoRepository prestamoRepository;

    public LibroService(LibroRepository libroRepository, LibroMapper libroMapper, AutorRepository autorRepository, PrestamoRepository prestamoRepository) {
        this.libroRepository = libroRepository;
        this.libroMapper = libroMapper;
        this.autorRepository = autorRepository;
        this.prestamoRepository = prestamoRepository;
    }

    public LibroResponseDTO create (LibroRequestDTO requestDTO){

        if(libroRepository.existsByIsbn(requestDTO.isbn())){
            throw new DuplicateResourceException("Ya existe un libro con este isbn");
        }
        List<Autor> autores = autorRepository.findAllById(requestDTO.autoresIds());
        if (autores.size() != requestDTO.autoresIds().size()){
            throw new ResourceNotFoundException("Uno o mas autores no existen");
        }

        Libro libro = libroMapper.toEntity(requestDTO);
        libro.getAutores().addAll(autores);
        Libro save = libroRepository.save(libro);
        return libroMapper.toDTO(save);
    }
    public List<LibroResponseDTO> findAll(){
        return libroRepository.findByActivoTrue().stream()
                .map(libro -> libroMapper.toDTO(libro))
                .toList();
    }
    public LibroResponseDTO findById (Long id){
        Libro libro = libroRepository.findByIdAndActivoTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Libro no encontrado"));
        return libroMapper.toDTO(libro);
    }
    @Transactional
    public LibroResponseDTO updatePatch(Long id, LibroPatchDTO patchDTO){
        Libro libro = libroRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Libro no encontrado"));

        if (patchDTO.titulo() != null){
            libro.setTitulo(patchDTO.titulo());
        }
        if (patchDTO.isbn() != null){
            if (libroRepository.existsByIsbnAndIdNot(patchDTO.isbn(), id)){
                throw new DuplicateResourceException("Ya existe un libro con este isbn");
            }
            libro.setIsbn(patchDTO.isbn());
        }
        if (patchDTO.anioPublicacion() != null){
            libro.setAnioPublicacion(patchDTO.anioPublicacion());
        }
        if (patchDTO.copiasTotales() != null){
            int prestados = libro.getCopiasTotales() - libro.getCopiasDisponibles();
            if  (patchDTO.copiasTotales() < prestados){
                throw new BusinessException("Las copias totales no pueden ser menos a las prestadas: " +prestados + " prestadas");
            }
            libro.setCopiasTotales(patchDTO.copiasTotales());
            libro.setCopiasDisponibles(patchDTO.copiasTotales() - prestados);
        }
        if (patchDTO.autoresIds() != null){
            if (patchDTO.autoresIds().isEmpty()){
                throw new BusinessException("El libro necesita al menos un autor");
            }
            List<Autor> autores = autorRepository.findAllById(patchDTO.autoresIds());
            if (autores.size() != patchDTO.autoresIds().size()){
                throw new ResourceNotFoundException("Uno o mas autores no existen");
            }
            libro.getAutores().clear();
            libro.getAutores().addAll(autores);
        }
        Libro saved = libroRepository.save(libro);
        return libroMapper.toDTO(saved);

    }
    public List<LibroResponseDTO> copiasDisp (){
        return libroRepository.findByCopiasDisponiblesGreaterThanAndActivoTrue(0).stream()
                .map(libroMapper::toDTO)
                .toList();
    }
    public LibroResponseDTO findByIsbn(String isbn){
        Libro libro = libroRepository.findByIsbn(isbn)
                .orElseThrow(() -> new ResourceNotFoundException("Libro no encontrado"));
        return libroMapper.toDTO(libro);
    }
    @Transactional
    public void deleteById (Long id){
        Libro libro = libroRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Libro no encontrado"));

        if (!libro.isActivo()){
            throw new BusinessException("El libro esta desactivado");
        }
        if (prestamoRepository.existsByLibroIdAndEstadoPrestamo(id, EstadoPrestamo.ACTIVO)){
            throw new BusinessException("No se puede desactivar un libro con prestamo activo");
        }
        libro.setActivo(false);
    }
    public Page<LibroResponseDTO> buscar(String titulo, Long autorId, Pageable pageable){
        return libroRepository.buscar(titulo, autorId, pageable)
                .map(libro -> libroMapper.toDTO(libro));
    }
    @Transactional
    public void reactivar(Long id){
        Libro libro = libroRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Libro no encontrado"));
        if (libro.isActivo()){
            throw new BusinessException("El libro esta activo");
        }
        libro.setActivo(true);
    }

}
