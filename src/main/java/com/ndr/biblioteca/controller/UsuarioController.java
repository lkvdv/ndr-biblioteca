package com.ndr.biblioteca.controller;

import com.ndr.biblioteca.dto.PrestamoResponseDTO;
import com.ndr.biblioteca.dto.UsuarioPatchDTO;
import com.ndr.biblioteca.dto.UsuarioRequestDTO;
import com.ndr.biblioteca.dto.UsuarioResponseDTO;
import com.ndr.biblioteca.service.UsuarioService;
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
    public UsuarioResponseDTO create (@RequestBody UsuarioRequestDTO requestDTO){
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
    public UsuarioResponseDTO update(@PathVariable Long id, @RequestBody UsuarioPatchDTO patchDTO){
        return usuarioService.updatePatch(id, patchDTO);
    }
    @GetMapping("/{id}/prestamos}")
    public List<PrestamoResponseDTO> listarPrestamos(@PathVariable Long id){
        return usuarioService.listarPrestamos(id);
    }
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id){
        usuarioService.deleteById(id);
    }
}
