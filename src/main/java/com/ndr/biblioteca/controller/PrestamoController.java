package com.ndr.biblioteca.controller;

import com.ndr.biblioteca.dto.PrestamoRequestDTO;
import com.ndr.biblioteca.dto.PrestamoResponseDTO;
import com.ndr.biblioteca.service.PrestamoService;
import jakarta.validation.Valid;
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
    public PrestamoResponseDTO create (@Valid @RequestBody PrestamoRequestDTO requestDTO, @RequestParam Long usuarioId) {
        return prestamoService.create(requestDTO, usuarioId);
    }
    @GetMapping
    public List<PrestamoResponseDTO> findAll(){
        return prestamoService.findAll();
    }
    @GetMapping("/{id}")
    public PrestamoResponseDTO findById(@PathVariable Long id){
        return prestamoService.findById(id);
    }
    @PostMapping("/{id}/devolver")
    public PrestamoResponseDTO devolverPrestamo(@PathVariable Long id, @RequestParam Long usuarioId) {
        return prestamoService.devolverPrestamo(id, usuarioId);
    }
    @PostMapping("/{id}/cancelar")
    public PrestamoResponseDTO cancelarPrestamo(@PathVariable Long id){
        return prestamoService.cancelarPrestamo(id);
    }
    @GetMapping("/vencidos")
    public List<PrestamoResponseDTO> vencidos(){
        return prestamoService.vencidos();
    }
    @PostMapping("/{id}/renovar")
    public PrestamoResponseDTO renovar(@PathVariable Long id, @RequestParam Long usuarioId) {
        return prestamoService.renovar(id, usuarioId);
    }
    @GetMapping("/activos")
    public List<PrestamoResponseDTO> activos(){
        return prestamoService.activos();
    }

}
