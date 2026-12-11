package com.ndr.biblioteca.repository;

import com.ndr.biblioteca.entity.Libro;
import com.ndr.biblioteca.entity.Prestamo;
import com.ndr.biblioteca.entity.Usuario;
import com.ndr.biblioteca.enums.EstadoPrestamo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PrestamoRepository extends JpaRepository<Prestamo, Long> {

    boolean existsByUsuarioAndLibroAndEstadoPrestamo(Usuario usuario, Libro libro, EstadoPrestamo estadoPrestamo);
}
