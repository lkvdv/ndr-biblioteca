package com.ndr.biblioteca.repository;

import com.ndr.biblioteca.entity.Autor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AutorRepository extends JpaRepository<Autor, Long> {

    @Query("""
    SELECT a FROM Autor a
    WHERE LOWER(a.nombre) LIKE LOWER(CONCAT('%', :texto, '%'))
       OR LOWER(a.apellido) LIKE LOWER(CONCAT('%', :texto, '%'))
""")
    List<Autor> buscarPorNombre(@Param("texto") String texto);
}
