package com.example.demo.controllers;

// --- MUDANÇA: Imports de DTOs ---
import com.example.demo.dtos.AtividadeResponseDTO;
import com.example.demo.dtos.CoordenadorCreateDTO;
import com.example.demo.dtos.CoordenadorResponseDTO;
import com.example.demo.dtos.DocumentoResponseDTO;

// --- MUDANÇA: Remoção de imports de Entidades ---
// import com.example.demo.models.Atividade;
// import com.example.demo.models.Coordenador;
// import com.example.demo.models.Documento;

import com.example.demo.services.AtividadeService;
import com.example.demo.services.CoordenadorService;
import com.example.demo.services.DocumentoService;

import jakarta.validation.Valid; // <-- Adicionado
import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.http.HttpStatus; // <-- Removido
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI; // <-- Adicionado
import java.util.List;

@RestController
@RequestMapping("/coordenador")
public class CoordenadorController {

    @Autowired
    private CoordenadorService coordenadorService;

    @Autowired
    private AtividadeService atividadeService;

    @Autowired
    private DocumentoService documentoService;

    @PostMapping
    public ResponseEntity<CoordenadorResponseDTO> create(@Valid @RequestBody CoordenadorCreateDTO coordenadorDTO) {
        // --- MUDANÇA: Recebe e retorna DTO ---
        CoordenadorResponseDTO novoCoordenadorDTO = coordenadorService.save(coordenadorDTO);
        
        // --- MUDANÇA: Retorna 201 Created com Location ---
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(novoCoordenadorDTO.getId())
                .toUri();
        return ResponseEntity.created(location).body(novoCoordenadorDTO);
    }

    @GetMapping
    public ResponseEntity<List<CoordenadorResponseDTO>> getAll() {
        // --- MUDANÇA: Retorna Lista de DTOs ---
        List<CoordenadorResponseDTO> coordenadoresDTO = coordenadorService.findAll();
        return ResponseEntity.ok(coordenadoresDTO);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CoordenadorResponseDTO> getById(@PathVariable Long id) {
        // --- MUDANÇA: Remove lógica de 404. Service lança exceção ---
        CoordenadorResponseDTO coordenadorDTO = coordenadorService.findById(id);
        return ResponseEntity.ok(coordenadorDTO);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> update(@PathVariable Long id, @Valid @RequestBody CoordenadorCreateDTO coordenadorDTO) {
        // --- MUDANÇA: Remove lógica de 404 e retorna 204 ---
        coordenadorService.update(id, coordenadorDTO);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        // --- MUDANÇA: Remove lógica de 404 (if/else) e retorna 204 ---
        coordenadorService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // --- Endpoints Relacionais também usam DTOs ---

    @GetMapping("/{id}/atividades")
    public ResponseEntity<List<AtividadeResponseDTO>> getAtividadesByCoordenador(@PathVariable Long id) {
        // --- MUDANÇA: Retorna DTOs de Atividade ---
        List<AtividadeResponseDTO> atividadesDTO = atividadeService.getByCoordenadorId(id);
        return ResponseEntity.ok(atividadesDTO);
    }
    
    @GetMapping("/{id}/documentos")
    public ResponseEntity<List<DocumentoResponseDTO>> getDocumentosByCoordenador(@PathVariable Long id) {
        // --- MUDANÇA: Retorna DTOs de Documento ---
        List<DocumentoResponseDTO> documentosDTO = documentoService.getByCoordenadorId(id);
        return ResponseEntity.ok(documentosDTO);
    }
}