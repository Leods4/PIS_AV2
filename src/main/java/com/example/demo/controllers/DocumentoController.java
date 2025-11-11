package com.example.demo.controllers;

// --- MUDANÇA: Imports de DTOs ---
import com.example.demo.dtos.DocumentoCreateDTO;
import com.example.demo.dtos.DocumentoResponseDTO;
import com.example.demo.dtos.DocumentoUpdateDTO; // DTO para atualizar status/observação

// --- MUDANÇA: Imports de Entidades removidos ---
// import com.example.demo.models.Documento; 

import com.example.demo.services.DocumentoService;

import jakarta.validation.Valid; // <-- Adicionado
import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.http.HttpStatus; // <-- Removido
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI; // <-- Adicionado
import java.util.List;
// import java.util.Optional; // <-- Removido

@RestController
@RequestMapping("/documento")
public class DocumentoController {

    @Autowired
    private DocumentoService documentoService;

    // Criar novo documento
    @PostMapping
    public ResponseEntity<DocumentoResponseDTO> create(@Valid @RequestBody DocumentoCreateDTO documentoDTO) {
        // --- MUDANÇA: Recebe DocumentoCreateDTO, retorna DocumentoResponseDTO ---
        DocumentoResponseDTO savedDocumento = documentoService.create(documentoDTO);
        
        // --- MUDANÇA: Retorna 201 Created com Location ---
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(savedDocumento.getId())
                .toUri();
        return ResponseEntity.created(location).body(savedDocumento);
    }

    // Buscar documento por ID
    @GetMapping("/{id}")
    public ResponseEntity<DocumentoResponseDTO> getById(@PathVariable Long id) {
        // --- MUDANÇA: Retorna DTO e remove lógica de 404 ---
        DocumentoResponseDTO documento = documentoService.getById(id);
        return ResponseEntity.ok(documento);
    }

    // Listar todos os documentos
    @GetMapping
    public ResponseEntity<List<DocumentoResponseDTO>> getAll() {
        // --- MUDANÇA: Retorna Lista de DTOs ---
        List<DocumentoResponseDTO> documentos = documentoService.getAll();
        return ResponseEntity.ok(documentos);
    }

    // Atualizar documento (status e observação)
    @PutMapping("/{id}")
    public ResponseEntity<Void> update(@PathVariable Long id, @Valid @RequestBody DocumentoUpdateDTO documentoUpdateDTO) {
        // --- MUDANÇA: Recebe DTO de atualização, remove lógica de 404  ---
        documentoService.update(id, documentoUpdateDTO);
        return ResponseEntity.noContent().build(); // 204 No Content
    }

    // Deletar documento
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        // --- MUDANÇA: Remove lógica de 404 (if/else) ---
        documentoService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // --- Endpoints Relacionais também usam DTOs ---

    // Listar documentos de um aluno
    @GetMapping("/aluno/{alunoId}")
    public ResponseEntity<List<DocumentoResponseDTO>> getByAlunoId(@PathVariable Long alunoId) {
        // --- MUDANÇA: Retorna Lista de DTOs ---
        List<DocumentoResponseDTO> documentos = documentoService.getByAlunoId(alunoId);
        return ResponseEntity.ok(documentos);
    }

    // Listar documentos de uma atividade
    @GetMapping("/atividade/{atividadeId}")
    public ResponseEntity<List<DocumentoResponseDTO>> getByAtividadeId(@PathVariable Long atividadeId) {
        // --- MUDANÇA: Retorna Lista de DTOs ---
        List<DocumentoResponseDTO> documentos = documentoService.getByAtividadeId(atividadeId);
        return ResponseEntity.ok(documentos);
    }

    // Listar documentos de um coordenador
    @GetMapping("/coordenador/{coordenadorId}")
    public ResponseEntity<List<DocumentoResponseDTO>> getByCoordenadorId(@PathVariable Long coordenadorId) {
        // --- MUDANÇA: Retorna Lista de DTOs ---
        List<DocumentoResponseDTO> documentos = documentoService.getByCoordenadorId(coordenadorId);
        return ResponseEntity.ok(documentos);
    }
}