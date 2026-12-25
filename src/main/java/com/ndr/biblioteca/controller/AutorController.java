package com.ndr.biblioteca.controller;

import com.ndr.biblioteca.dto.AutorRequestDTO;
import com.ndr.biblioteca.dto.AutorResponseDTO;
import com.ndr.biblioteca.dto.LibroResponseDTO;
import com.ndr.biblioteca.service.AutorService;
import jakarta.validation.Valid;
import org.springframework.data.repository.query.Param;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/autores")
public class AutorController {

    private final AutorService autorService;

    public AutorController(AutorService autorService) {
        this.autorService = autorService;
    }

    @PostMapping
    public AutorResponseDTO create (@Valid @RequestBody AutorRequestDTO requestDTO){
        return autorService.create(requestDTO);
    }
    @GetMapping
    public List<AutorResponseDTO> findAll(){
        return autorService.findAll();
    }
    @GetMapping("/{id}")
    public AutorResponseDTO findById(@PathVariable Long id){
        return autorService.findById(id);
    }
    @PutMapping("/{id}")
    public AutorResponseDTO update(@PathVariable Long id, @Valid @RequestBody AutorRequestDTO requestDTO){
        return autorService.update(id, requestDTO);
    }
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id){
        autorService.deleteById(id);
    }
    @GetMapping("/buscar")
    public List<AutorResponseDTO> buscarPorNombre(@RequestParam ("texto") String texto){
        return autorService.buscarPorNombre(texto);
    }
    @GetMapping("/{id}/libros")
    public List<LibroResponseDTO> findLibroByAutorId(@PathVariable Long id){
        return autorService.findLibroByAutor(id);
    }
}
