package com.example.demo.controllers;

import java.net.URI; // <-- Adicionado
import java.util.List;
// import java.util.Map; // <-- Removido

import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.http.HttpStatus; // <-- Removido
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder; // <-- Adicionado

// --- MUDANÇA: Imports de DTOs ---
import com.example.demo.dtos.InscricaoCreateDTO;
import com.example.demo.dtos.InscricaoResponseDTO;
import com.example.demo.dtos.InscricaoUpdateStatusDTO; // DTO Específico para status

// --- MUDANÇA: Import de Entidade removido ---
// import com.example.demo.models.Inscricao;

import com.example.demo.services.InscricaoService;

import jakarta.validation.Valid; // <-- Adicionado

@RestController
@RequestMapping("/inscricao")
public class InscricaoController {

    @Autowired
    private InscricaoService inscricaoService;

    @PostMapping
    public ResponseEntity<InscricaoResponseDTO> create(@Valid @RequestBody InscricaoCreateDTO inscricaoDTO) {
        // --- MUDANÇA: Recebe DTO, Retorna DTO ---
        InscricaoResponseDTO inscricaoSalva = inscricaoService.save(inscricaoDTO);
        
        // --- MUDANÇA: Retorna 201 Created com Location ---
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(inscricaoSalva.getId())
                .toUri();
        return ResponseEntity.created(location).body(inscricaoSalva);
    }

    @GetMapping("/{id}")
    public ResponseEntity<InscricaoResponseDTO> getById(@PathVariable Long id) {
        // --- MUDANÇA: Retorna DTO e remove lógica de 404 ---
        InscricaoResponseDTO inscricao = inscricaoService.findById(id);
        return ResponseEntity.ok(inscricao);
    }
    
    @GetMapping
    public ResponseEntity<List<InscricaoResponseDTO>> getAll() {
        // --- MUDANÇA: Retorna Lista de DTOs ---
        List<InscricaoResponseDTO> inscricoes = inscricaoService.findAll();
        return ResponseEntity.ok(inscricoes);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody InscricaoUpdateStatusDTO statusDTO) {
        // --- MUDANÇA: Recebe DTO específico, remove lógica 404 ---
        inscricaoService.updateStatus(id, statusDTO);
        return ResponseEntity.noContent().build(); // 204 No Content
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        // --- MUDANÇA: Remove lógica de 404 (if/else) ---
        inscricaoService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}