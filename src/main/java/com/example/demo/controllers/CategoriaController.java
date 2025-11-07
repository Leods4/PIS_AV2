package com.example.demo.controllers;

import java.net.URI; // <-- Adicionado
import java.util.List;
// import java.util.Optional; // <-- Removido

import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.http.HttpStatus; // <-- Removido
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder; // <-- Adicionado

// --- MUDANÇA: Imports de DTOs ---
import com.example.demo.dtos.AtividadeResponseDTO;
import com.example.demo.dtos.CategoriaCreateDTO;
import com.example.demo.dtos.CategoriaResponseDTO;

// --- MUDANÇA: Imports de Entidades removidos ---
// import com.example.demo.models.Atividade;
// import com.example.demo.models.Categoria;

import com.example.demo.services.AtividadeService;
import com.example.demo.services.CategoriaService;

import jakarta.validation.Valid; // <-- Adicionado

@RestController
@RequestMapping("/categoria")
public class CategoriaController {

    @Autowired
    private CategoriaService categoriaService;

    @Autowired
    private AtividadeService atividadeService;

    @PostMapping
    public ResponseEntity<CategoriaResponseDTO> create(@Valid @RequestBody CategoriaCreateDTO categoriaDTO) {
        // --- MUDANÇA: Recebe e retorna DTO ---
        CategoriaResponseDTO savedDTO = categoriaService.create(categoriaDTO);
        
        // --- MUDANÇA: Retorna 201 Created com Location ---
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(savedDTO.getId())
                .toUri();
        return ResponseEntity.created(location).body(savedDTO);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoriaResponseDTO> getById(@PathVariable Long id) {
        // --- MUDANÇA: Remove lógica de 404. Service lança exceção ---
        CategoriaResponseDTO categoriaDTO = categoriaService.getById(id);
        return ResponseEntity.ok(categoriaDTO);
    }

    @GetMapping
    public ResponseEntity<List<CategoriaResponseDTO>> getAll() {
        // --- MUDANÇA: Retorna Lista de DTOs ---
        List<CategoriaResponseDTO> categoriasDTO = categoriaService.getAll();
        return ResponseEntity.ok(categoriasDTO);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> update(@PathVariable Long id, @Valid @RequestBody CategoriaCreateDTO categoriaAtualizada) {
        // --- MUDANÇA: Remove lógica de 404 e retorna 204 ---
        categoriaService.update(id, categoriaAtualizada);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        // --- MUDANÇA: Remove lógica de 404 (if/else) e retorna 204 ---
        categoriaService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // --- Endpoint Relacional também usa DTOs ---
    
    @GetMapping("/{id}/atividades")
    public ResponseEntity<List<AtividadeResponseDTO>> getAtividadesByCategoria(@PathVariable Long id) {
        // --- MUDANÇA: Retorna DTOs de Atividade ---
        List<AtividadeResponseDTO> atividades = atividadeService.getByCategoriaId(id);
        return ResponseEntity.ok(atividades);
    }
}