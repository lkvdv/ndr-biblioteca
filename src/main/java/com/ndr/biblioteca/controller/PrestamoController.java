package com.ndr.biblioteca.controller;

import com.ndr.biblioteca.dto.PrestamoRequestDTO;
import com.ndr.biblioteca.dto.PrestamoResponseDTO;
import com.ndr.biblioteca.service.PrestamoService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/prestamos")
public class PrestamoController {

    private final PrestamoService prestamoService;

    public PrestamoController(PrestamoService prestamoService) {
        this.prestamoService = prestamoService;
    }

    @PostMapping
    public PrestamoResponseDTO create (@RequestBody PrestamoRequestDTO requestDTO){
        return prestamoService.create(requestDTO);
    }
    @GetMapping
    public List<PrestamoResponseDTO> findAll(){
        return prestamoService.findAll();
    }
    @GetMapping("/{id}")
    public PrestamoResponseDTO findById(@PathVariable Long id){
        return prestamoService.findById(id);
    }
    @PostMapping("/devolver/{id}")
    public PrestamoResponseDTO devolverPrestamo(@PathVariable Long id){
        return prestamoService.devolverPrestamo(id);
    }

}
