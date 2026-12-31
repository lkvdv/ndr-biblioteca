package com.ndr.biblioteca.controller;

import com.ndr.biblioteca.dto.LibroPatchDTO;
import com.ndr.biblioteca.dto.LibroRequestDTO;
import com.ndr.biblioteca.dto.LibroResponseDTO;
import com.ndr.biblioteca.service.LibroService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/libros")
public class LibroController {

    private final LibroService libroService;

    public LibroController(LibroService libroService) {
        this.libroService = libroService;
    }

    @PostMapping
    public LibroResponseDTO create (@Valid @RequestBody LibroRequestDTO requestDTO){
        return libroService.create(requestDTO);
    }
    @GetMapping("/{id}")
    public LibroResponseDTO findById(@PathVariable Long id){
        return libroService.findById(id);
    }
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id){
        libroService.deleteById(id);
    }
    @GetMapping
    public Page<LibroResponseDTO> buscar (@RequestParam(required = false) String titulo, @RequestParam(required = false) Long autorId,
                                          Pageable pageable){
        return libroService.buscar(titulo, autorId, pageable);
    }
    @PatchMapping("/{id}")
    public LibroResponseDTO update(@PathVariable Long id, @Valid @RequestBody LibroPatchDTO patchDTO){
        return libroService.updatePatch(id, patchDTO);
    }
    @GetMapping("/copias-disponibles")
    public List<LibroResponseDTO> copiasDisponibles(){
        return libroService.copiasDisp();
    }
    @GetMapping("/isbn/{isbn}")
    public LibroResponseDTO findByIsbn(@PathVariable String isbn){
        return libroService.findByIsbn(isbn);
    }
    @PatchMapping("/reactivar/{id}")
    public void reactivar(@PathVariable Long id){
        libroService.reactivar(id);
    }
}
