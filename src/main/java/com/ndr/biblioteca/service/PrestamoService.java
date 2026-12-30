package com.ndr.biblioteca.service;

import com.ndr.biblioteca.dto.PrestamoRequestDTO;
import com.ndr.biblioteca.dto.PrestamoResponseDTO;
import com.ndr.biblioteca.entity.Libro;
import com.ndr.biblioteca.entity.Prestamo;
import com.ndr.biblioteca.entity.Usuario;
import com.ndr.biblioteca.enums.EstadoPrestamo;
import com.ndr.biblioteca.exception.BusinessException;
import com.ndr.biblioteca.exception.DuplicateResourceException;
import com.ndr.biblioteca.exception.ResourceNotFoundException;
import com.ndr.biblioteca.mapper.PrestamoMapper;
import com.ndr.biblioteca.repository.LibroRepository;
import com.ndr.biblioteca.repository.PrestamoRepository;
import com.ndr.biblioteca.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class PrestamoService {

    private static final int DIAS_PRESTAMO = 14;
    private static final int MAX_RENOVACIONES = 3;
    private static final int DIAS_RENOVACION = 7;
    private static final int MAX_PRESTAMOS = 3;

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
    public PrestamoResponseDTO create(PrestamoRequestDTO requestDTO, Long usuarioId) {

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
        Libro libro = libroRepository.findById(requestDTO.libroId())
                .orElseThrow(() -> new ResourceNotFoundException("Libro no encontrado"));
        if  (!usuario.isActivo()){
            throw new BusinessException("Usuario no activo");
        }
        if (!libro.isActivo()){
            throw new BusinessException("Libro no activo");
        }
        long prestamosActivos = prestamoRepository.countByUsuarioAndEstadoPrestamo(usuario, EstadoPrestamo.ACTIVO);
        if  (prestamosActivos >= MAX_PRESTAMOS){
            throw new BusinessException("Ya superaste el limite de 3 prestamos");
        }
        if (libro.getCopiasDisponibles() <= 0) {
            throw new BusinessException("No hay copias disponibles");
        }

        if (prestamoRepository.existsByUsuarioAndLibroAndEstadoPrestamo(usuario, libro, EstadoPrestamo.ACTIVO)){
            throw new DuplicateResourceException("El usuario ya tiene este libro en prestamo");
        }

        libro.setCopiasDisponibles(libro.getCopiasDisponibles() - 1);
        libroRepository.save(libro);

        Prestamo prestamo = Prestamo.builder()
                .usuario(usuario)
                .libro(libro)
                .fechaPrestamo(LocalDate.now())
                .fechaLimite(LocalDate.now().plusDays(DIAS_PRESTAMO))
                .estadoPrestamo(EstadoPrestamo.ACTIVO)
                .build();

        Prestamo saved = prestamoRepository.save(prestamo);
        return prestamoMapper.toResponseDTO(saved);
    }
    @Transactional
    public PrestamoResponseDTO devolverPrestamo (Long id, Long usuarioId){
        Prestamo prestamo = prestamoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Prestamo no encontrado"));
        if (!prestamo.getUsuario().getId().equals(usuarioId)){
            throw new BusinessException("No tienes permiso para devolver este libro");
        }
        EstadoPrestamo estado = prestamo.getEstadoPrestamo();
        if  (estado == EstadoPrestamo.DEVUELTO || estado == EstadoPrestamo.CANCELADO){
            throw new BusinessException("El prestamo ya fue devuelto");
        }
        prestamo.setFechaDevolucion(LocalDate.now());
        prestamo.setEstadoPrestamo(EstadoPrestamo.DEVUELTO);

        Libro libro = prestamo.getLibro();
        libro.setCopiasDisponibles(libro.getCopiasDisponibles() + 1);
        libroRepository.save(libro);
        Prestamo saved =  prestamoRepository.save(prestamo);
        return prestamoMapper.toResponseDTO(saved);
    }
    @Transactional
    public PrestamoResponseDTO renovar (Long id, Long usuarioId){
        Prestamo prestamo =  prestamoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Prestamo no encontrado"));
        if (!prestamo.getUsuario().getId().equals(usuarioId)){
            throw new BusinessException("No tienes permiso para renovar este libro");
        }
        if (prestamo.getEstadoPrestamo() != EstadoPrestamo.ACTIVO){
            throw new BusinessException("El prestamo no esta activo");
        }
        if (prestamo.getFechaLimite().isBefore(LocalDate.now())){
            throw new BusinessException("El prestamo esta vencido");
        }
        if (prestamo.getRenovaciones() >= MAX_RENOVACIONES){
            throw new BusinessException("Se alcanzo el limite de " + MAX_RENOVACIONES + " renovaciones");
        }
        prestamo.setFechaLimite(prestamo.getFechaLimite().plusDays(DIAS_RENOVACION));
        prestamo.setRenovaciones(prestamo.getRenovaciones() + 1);
        return prestamoMapper.toResponseDTO(prestamo);
    }
    public List<PrestamoResponseDTO> findAll(){
        return prestamoRepository.findAll().stream()
                .map(prestamo -> prestamoMapper.toResponseDTO(prestamo))
                .toList();
    }
    public PrestamoResponseDTO findById(Long id){
        Prestamo prestamo = prestamoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Prestamo no encontrado"));
        return prestamoMapper.toResponseDTO(prestamo);
    }
    //no se borra, se cancela, pasaria de eliminar a "cancelar"
    @Transactional
    public PrestamoResponseDTO cancelarPrestamo(Long id){
        Prestamo prestamo = prestamoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Prestamo no encontrado"));

        if  (prestamo.getEstadoPrestamo() != EstadoPrestamo.ACTIVO){
            throw new BusinessException("Solo se pueden cancelar prestamos activos");
        }
        prestamo.setEstadoPrestamo(EstadoPrestamo.CANCELADO);
        prestamo.setFechaDevolucion(LocalDate.now());

        Libro libro = prestamo.getLibro();
        libro.setCopiasDisponibles(libro.getCopiasDisponibles() + 1);
        Prestamo saved = prestamoRepository.save(prestamo);
        return  prestamoMapper.toResponseDTO(saved);
    }
    public List<PrestamoResponseDTO> vencidos (){
        return prestamoRepository.findByEstadoPrestamoAndFechaLimiteBefore(EstadoPrestamo.ACTIVO, LocalDate.now())
                .stream()
                .map(prestamoMapper::toResponseDTO)
                .toList();
    }
    public List<PrestamoResponseDTO> activos () {
        return prestamoRepository.findByEstadoPrestamo(EstadoPrestamo.ACTIVO)
                .stream()
                .map(prestamoMapper::toResponseDTO)
                .toList();
    }
    /*
    private Prestamo existePrestamo(Long id){
        Prestamo prestamo = prestamoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Prestamo no encontrado"));
        return prestamo;
    }

     */
}
