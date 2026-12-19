package com.ndr.biblioteca.repository;

import com.ndr.biblioteca.entity.Libro;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.awt.print.Pageable;
import java.util.List;
import java.util.Optional;

public interface LibroRepository extends JpaRepository<Libro, Long> {

    boolean existsByIsbn(String isbn);
    boolean existsByIsbnAndIdNot(String isbn, Long id);
    boolean existsByAutoresId(Long id);
    List<Libro> findByAutoresId(Long id);
    List<Libro> findByActivoTrue();
    Optional<Libro> findByIdAndActivoTrue(Long id);
    List<Libro> findByAutorIdAndActivoTrue(Long id);
    List<Libro> findByCopiasDisponiblesGreaterThanAndActivoTrue(Integer copiasDisponibles);
    Optional<Libro> findByIsbn(String isbn);

    @Query("""
    SELECT l FROM Libro l
    WHERE l.activo = true
      AND (:titulo IS NULL OR LOWER(l.titulo) LIKE LOWER(CONCAT('%', :titulo, '%')))
      AND (:autorId IS NULL OR EXISTS (SELECT a FROM l.autores a WHERE a.id = :autorId))
""")
    Page<Libro> buscar (@Param("titulo") String titulo, @Param("autorId") Long autorId, Pageable pageable);
}
