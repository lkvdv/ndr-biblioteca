package com.ndr.biblioteca.repository;

import com.ndr.biblioteca.entity.Resena;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ResenaRepository extends JpaRepository<Resena, Long> {

    boolean existsByLibroIdAndUsuarioId (Long libroId, Long usuarioId);

    @Query("""
           SELECT r FROM Resena r
           WHERE r.libro.activo = true
             AND (:titulo IS NULL OR LOWER(r.libro.titulo) LIKE LOWER(CONCAT('%', :titulo, '%')))
           """)
    Page<Resena> buscarPorTituloLibro (@Param("titulo") String titulo, Pageable pageable);

    @Query("SELECT COALESCE(AVG(r.puntuacion), 0.0) FROM Resena r WHERE r.libro.id = :libroId")
    Double obtenerPromedioPorLibro(@Param("libroId") Long libroId);

    long countByLibroId(Long libroId);
}
