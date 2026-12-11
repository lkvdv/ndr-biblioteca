package com.ndr.biblioteca.controller;

import com.ndr.biblioteca.dto.LibroRequestDTO;
import com.ndr.biblioteca.dto.LibroResponseDTO;
import com.ndr.biblioteca.service.LibroService;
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
    public LibroResponseDTO create (@RequestBody LibroRequestDTO requestDTO){
        return libroService.create(requestDTO);
    }
    @GetMapping
    public List<LibroResponseDTO> findAll(){
        return libroService.findAll();
    }
    @GetMapping("/{id}")
    public LibroResponseDTO findById(@PathVariable Long id){
        return libroService.findById(id);
    }
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id){
        libroService.deleteById(id);
    }

}
