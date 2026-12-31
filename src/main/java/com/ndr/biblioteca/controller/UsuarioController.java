package com.ndr.biblioteca.controller;

import com.ndr.biblioteca.dto.PrestamoResponseDTO;
import com.ndr.biblioteca.dto.UsuarioPatchDTO;
import com.ndr.biblioteca.dto.UsuarioRequestDTO;
import com.ndr.biblioteca.dto.UsuarioResponseDTO;
import com.ndr.biblioteca.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService){
        this.usuarioService = usuarioService;
    }

    @PostMapping
    public UsuarioResponseDTO create (@Valid @RequestBody UsuarioRequestDTO requestDTO){
        return  usuarioService.create(requestDTO);
    }
    @GetMapping
    public List<UsuarioResponseDTO> findAll(){
        return usuarioService.findAll();
    }
    @GetMapping("/{id}")
    public UsuarioResponseDTO findById(@PathVariable Long id){
        return usuarioService.findById(id);
    }
    @PutMapping("/{id}")
    public UsuarioResponseDTO update(@PathVariable Long id, @Valid @RequestBody UsuarioPatchDTO patchDTO){
        return usuarioService.updatePatch(id, patchDTO);
    }
    @GetMapping("/{id}/prestamos")
    public List<PrestamoResponseDTO> historialPrestamos(@PathVariable Long id){
        return usuarioService.historialPrestamos(id);
    }
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id){
        usuarioService.deleteById(id);
    }
    @PostMapping("/{id}/reactivar")
    public void reactivar(@PathVariable Long id){
        usuarioService.reactivar(id);
    }
    @GetMapping("/{id}/prestamos-activos")
    public List<PrestamoResponseDTO> prestamosActivos(@PathVariable Long id){
        return usuarioService.prestamosActivos(id);
    }

}
