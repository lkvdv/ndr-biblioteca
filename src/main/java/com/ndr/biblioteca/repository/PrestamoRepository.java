package com.ndr.biblioteca.repository;

import com.ndr.biblioteca.entity.Libro;
import com.ndr.biblioteca.entity.Prestamo;
import com.ndr.biblioteca.entity.Usuario;
import com.ndr.biblioteca.enums.EstadoPrestamo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface PrestamoRepository extends JpaRepository<Prestamo, Long> {

    boolean existsByUsuarioAndLibroAndEstadoPrestamo(Usuario usuario, Libro libro, EstadoPrestamo estadoPrestamo);
    List<Prestamo> findByUsuarioId(Long id);
    boolean existsByUsuarioIdAndEstadoPrestamo(Long id,  EstadoPrestamo estadoPrestamo);
    boolean existsByLibroIdAndEstadoPrestamo(Long id, EstadoPrestamo estadoPrestamo);
    List<Prestamo> findByEstadoPrestamoAndFechaLimiteBefore(EstadoPrestamo estadoPrestamo, LocalDate fecha);
    List<Prestamo> findByEstadoPrestamo(EstadoPrestamo estadoPrestamo);
    long countByUsuarioAndEstadoPrestamo(Usuario usuario, EstadoPrestamo estado);
    List<Prestamo> findByUsuarioIdAndEstadoPrestamo(Long id, EstadoPrestamo estado);
}
