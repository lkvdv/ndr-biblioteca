package com.ndr.biblioteca.repository;

import com.ndr.biblioteca.entity.Libro;
import com.ndr.biblioteca.enums.EstadoPrestamo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface LibroRepository extends JpaRepository<Libro, Long> {

    boolean existsByIsbn(String isbn);
    boolean existsByIsbnAndIdNot(String isbn, Long id);
    boolean existsByAutoresId(Long id);
    boolean existsByIdAndActivoTrue(Long id);
    List<Libro> findByActivoTrue();
    Optional<Libro> findByIdAndActivoTrue(Long id);
    List<Libro> findByCopiasDisponiblesGreaterThanAndActivoTrue(Integer copiasDisponibles);
    Optional<Libro> findByIsbnAndActivoTrue(String isbn);
    List<Libro> findByAutoresIdAndActivoTrue(Long autorId);

    @Query("""
    SELECT l FROM Libro l
    WHERE l.activo = true
      AND (:titulo IS NULL OR LOWER(l.titulo) LIKE LOWER(CONCAT('%', CAST(:titulo AS string), '%')))
      AND (:autorId IS NULL OR EXISTS (SELECT a FROM l.autores a WHERE a.id = :autorId))
""")
    Page<Libro> buscar(@Param("titulo") String titulo, @Param("autorId") Long autorId, Pageable pageable);
}
