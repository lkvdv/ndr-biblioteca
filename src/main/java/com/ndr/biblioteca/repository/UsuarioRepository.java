package com.ndr.biblioteca.repository;

import com.ndr.biblioteca.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    List<Usuario> findByActivoTrue();
    Optional<Usuario> findByIdAndActivoTrue(Long id);
    boolean existsByEmailIgnoreCaseAndIdNot(String email,  Long id);
    boolean existsByEmailIgnoreCase(String email);
}
