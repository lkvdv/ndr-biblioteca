package com.ndr.biblioteca.service;

import com.ndr.biblioteca.dto.PrestamoRequestDTO;
import com.ndr.biblioteca.dto.PrestamoResponseDTO;
import com.ndr.biblioteca.entity.Libro;
import com.ndr.biblioteca.entity.Prestamo;
import com.ndr.biblioteca.entity.Usuario;
import com.ndr.biblioteca.enums.EstadoPrestamo;
import com.ndr.biblioteca.mapper.PrestamoMapper;
import com.ndr.biblioteca.repository.LibroRepository;
import com.ndr.biblioteca.repository.PrestamoRepository;
import com.ndr.biblioteca.repository.UsuarioRepository;
import lombok.Builder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class PrestamoService {

    private final PrestamoRepository prestamoRepository;
    private final UsuarioRepository usuarioRepository;
    private final LibroRepository libroRepository;
    private final PrestamoMapper  prestamoMapper;

    public PrestamoService(PrestamoRepository prestamoRepository, UsuarioRepository usuarioRepository, LibroRepository libroRepository, PrestamoMapper prestamoMapper) {
        this.prestamoRepository = prestamoRepository;
        this.usuarioRepository = usuarioRepository;
        this.libroRepository = libroRepository;
        this.prestamoMapper = prestamoMapper;
    }

    @Transactional
    public PrestamoResponseDTO create(PrestamoRequestDTO requestDTO) {

        Usuario usuario = usuarioRepository.findById(requestDTO.usuarioId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        Libro libro = libroRepository.findById(requestDTO.libroId())
                .orElseThrow(() -> new RuntimeException("Libro no encontrado"));
        if  (!usuario.isActivo()){
            throw new RuntimeException("Usuario no activo");
        }
        if (!libro.isActivo()){
            throw new RuntimeException("Libro no activo");
        }

        if (libro.getCopiasDisponibles() <= 0) {
            throw new RuntimeException("No hay copias disponibles");
        }

        if (prestamoRepository.existsByUsuarioAndLibroAndEstadoPrestamo(usuario, libro, EstadoPrestamo.ACTIVO)){
            throw new RuntimeException("El usuario ya tiene este libro en prestamo");
        }

        libro.setCopiasDisponibles(libro.getCopiasDisponibles() - 1);
        libroRepository.save(libro);

        Prestamo prestamo = Prestamo.builder()
                .usuario(usuario)
                .libro(libro)
                .fechaPrestamo(LocalDate.now())
                .fechaLimite(LocalDate.now().plusDays(14))
                .estadoPrestamo(EstadoPrestamo.ACTIVO)
                .build();

        Prestamo saved = prestamoRepository.save(prestamo);
        return prestamoMapper.toResponseDTO(saved);
    }
    @Transactional
    public PrestamoResponseDTO devolverPrestamo (Long id){
        Prestamo prestamo = prestamoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Prestamo no encontrado"));

        EstadoPrestamo estado = prestamo.getEstadoPrestamo();
        if  (estado == EstadoPrestamo.DEVUELTO || estado == EstadoPrestamo.CANCELADO){
            throw new RuntimeException("El prestamo ya fue devuelto");
        }
        prestamo.setFechaDevolucion(LocalDate.now());
        prestamo.setEstadoPrestamo(EstadoPrestamo.DEVUELTO);

        Libro libro = prestamo.getLibro();
        libro.setCopiasDisponibles(libro.getCopiasDisponibles() + 1);
        libroRepository.save(libro);
        Prestamo saved =  prestamoRepository.save(prestamo);
        return prestamoMapper.toResponseDTO(saved);
    }
    public List<PrestamoResponseDTO> findAll(){
        return prestamoRepository.findAll().stream()
                .map(prestamo -> prestamoMapper.toResponseDTO(prestamo))
                .toList();
    }
    public PrestamoResponseDTO findById(Long id){
        Prestamo prestamo = prestamoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Prestamo no encontrado"));
        return prestamoMapper.toResponseDTO(prestamo);
    }
    //no se borra, se cancela, pasaria de eliminar a "cancelar"
    @Transactional
    public PrestamoResponseDTO cancelarPrestamo(Long id){
        Prestamo prestamo = prestamoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Prestamo no encontrado"));

        if  (prestamo.getEstadoPrestamo() != EstadoPrestamo.ACTIVO){
            throw new RuntimeException("Solo se pueden cancelar prestamos activos");
        }
        prestamo.setEstadoPrestamo(EstadoPrestamo.CANCELADO);
        prestamo.setFechaDevolucion(LocalDate.now());

        Libro libro = prestamo.getLibro();
        libro.setCopiasDisponibles(libro.getCopiasDisponibles() + 1);
        Prestamo saved = prestamoRepository.save(prestamo);
        return  prestamoMapper.toResponseDTO(saved);
    }
    /*
    private Prestamo existePrestamo(Long id){
        Prestamo prestamo = prestamoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Prestamo no encontrado"));
        return prestamo;
    }

     */
}
