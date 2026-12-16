package com.ndr.biblioteca.repository;

import com.ndr.biblioteca.entity.Libro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LibroRepository extends JpaRepository<Libro, Long> {

    boolean existsByIsbn(String isbn);
    boolean existsByIsbnAndIdNot(String isbn, Long id);
    boolean existsByAutoresId(Long id);
    List<Libro> findByAutoresId(Long id);

}
