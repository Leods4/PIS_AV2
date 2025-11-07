package com.example.demo.controllers;

import java.net.URI; // <-- Adicionado
import java.util.List;
// import java.util.Optional; // <-- Removido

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
import com.example.demo.dtos.AtividadeCreateDTO;
import com.example.demo.dtos.AtividadeResponseDTO;
import com.example.demo.dtos.DocumentoResponseDTO;
import com.example.demo.dtos.InscricaoResponseDTO;

// --- MUDANÇA: Imports de Entidades removidos ---
// import com.example.demo.models.Atividade;
// import com.example.demo.models.Documento;
// import com.example.demo.models.Inscricao;

import com.example.demo.services.AtividadeService;
import com.example.demo.services.DocumentoService;
import com.example.demo.services.InscricaoService;

import jakarta.validation.Valid; // <-- Adicionado

@RestController
@RequestMapping("/atividade")
public class AtividadeController {

    @Autowired
    private AtividadeService atividadeService;
    
    @Autowired
    private InscricaoService inscricaoService;

    @Autowired
    private DocumentoService documentoService;

    @PostMapping
    public ResponseEntity<AtividadeResponseDTO> create(@Valid @RequestBody AtividadeCreateDTO atividadeDTO) {
        // --- MUDANÇA: Recebe e retorna DTO ---
        AtividadeResponseDTO novaAtividade = atividadeService.create(atividadeDTO);
        
        // --- MUDANÇA: Retorna 201 Created com Location ---
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(novaAtividade.getId())
                .toUri();
        return ResponseEntity.created(location).body(novaAtividade);
    }

    @GetMapping
    public ResponseEntity<List<AtividadeResponseDTO>> getAll() {
        // --- MUDANÇA: Retorna Lista de DTOs ---
        List<AtividadeResponseDTO> atividades = atividadeService.getAll();
        return ResponseEntity.ok(atividades);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AtividadeResponseDTO> getById(@PathVariable Long id) {
        // --- MUDANÇA: Remove lógica de 404. Service lança exceção ---
        AtividadeResponseDTO atividade = atividadeService.getById(id);
        return ResponseEntity.ok(atividade);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> update(@PathVariable Long id, @Valid @RequestBody AtividadeCreateDTO dadosAtualizados) {
        // --- MUDANÇA: Remove lógica de 404 e retorna 204 ---
        atividadeService.update(id, dadosAtualizados);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        // --- MUDANÇA: Remove lógica de 404 (if/else) e retorna 204 ---
        atividadeService.delete(id);
        return ResponseEntity.noContent().build();
    }
    
    // --- Endpoints Relacionais também usam DTOs ---

    @GetMapping("/{id}/inscricoes")
    public ResponseEntity<List<InscricaoResponseDTO>> getInscricoesByAtividade(@PathVariable Long id) {
        // --- MUDANÇA: Retorna DTOs de Inscrição ---
        List<InscricaoResponseDTO> inscricoes = inscricaoService.findByAtividadeId(id);
        return ResponseEntity.ok(inscricoes);
    }

    @GetMapping("/{id}/documentos")
    public ResponseEntity<List<DocumentoResponseDTO>> getDocumentosByAtividade(@PathVariable Long id) {
        // --- MUDANÇA: Retorna DTOs de Documento ---
        List<DocumentoResponseDTO> documentos = documentoService.getByAtividadeId(id);
        return ResponseEntity.ok(documentos);
    }
}