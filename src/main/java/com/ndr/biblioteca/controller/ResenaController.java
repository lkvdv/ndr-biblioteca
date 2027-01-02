package com.ndr.biblioteca.controller;

import com.ndr.biblioteca.dto.LibroCalificacionDTO;
import com.ndr.biblioteca.dto.ResenaRequestDTO;
import com.ndr.biblioteca.dto.ResenaResponseDTO;
import com.ndr.biblioteca.dto.ResenaUpdateDTO;
import com.ndr.biblioteca.service.ResenaService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/resenas")
public class ResenaController {

    private final ResenaService resenaService;

    public ResenaController(ResenaService resenaService) {
        this.resenaService = resenaService;
    }

    @PostMapping
    public ResenaResponseDTO crearResena(@Valid@RequestBody ResenaRequestDTO requestDTO){
        return resenaService.create(requestDTO);
    }
    @GetMapping
    public Page<ResenaResponseDTO> buscar (@RequestParam(required = false) String titulo, Pageable pageable){
        return resenaService.buscarPorTituloLibro(titulo, pageable);
    }
    @PutMapping("/{resenaId}")
    public ResenaResponseDTO actualizarResena(@Valid @RequestBody ResenaUpdateDTO updateDTO, @PathVariable Long resenaId, @RequestParam Long usuarioId){
        return resenaService.update(resenaId, updateDTO,usuarioId);
    }
    @DeleteMapping("/{id}")
    public void deleteResena(@PathVariable Long id, @RequestParam Long usuarioId){
        resenaService.deleteResena(id, usuarioId);
    }
    @GetMapping("/{libroId}")
    public LibroCalificacionDTO obtenerCalificacionPorLibro(@PathVariable Long libroId){
        return resenaService.obtenerCalificacionPorLibro(libroId);
    }
}
