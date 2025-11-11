package com.example.demo.controllers;

// --- MUDANÇA: Imports de DTOs adicionados ---
import java.net.URI; // DTO para criação/atualização
import java.util.List; // DTO para resposta (sem dados sensíveis)

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity; // <-- Adicionado para validar DTOs
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping; // <-- Adicionado para o 'Created' response
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.example.demo.dtos.AlunoCreateDTO;
import com.example.demo.dtos.AlunoResponseDTO;
import com.example.demo.services.AlunoService;

import jakarta.validation.Valid;
// import java.util.Optional; // <-- Não é mais necessário, o service lidará com exceções
// import org.springframework.http.HttpStatus; // <-- Não é mais necessário

@RestController
@RequestMapping("/aluno")
// @CrossOrigin (Não é necessário aqui, pois a AV2 fará uma configuração global em WebConfig) [cite: 35, 36]
public class AlunoController {

    @Autowired
    private AlunoService alunoService;

    // Criar novo aluno
    @PostMapping
    public ResponseEntity<AlunoResponseDTO> create(@Valid @RequestBody AlunoCreateDTO alunoDTO) {
        // --- MUDANÇA: try-catch removido --- 
        // A exceção (ex: CPF duplicado) será lançada pelo service
        // e capturada pelo GlobalExceptionHandler [cite: 15, 39]
        
        // --- MUDANÇA: Recebe e retorna DTO --- [cite: 52, 59]
        AlunoResponseDTO alunoSalvoDTO = alunoService.create(alunoDTO);

        // Retorna 201 Created com a localização do novo recurso
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(alunoSalvoDTO.getId()) // Assumindo que AlunoResponseDTO tem getId()
                .toUri();

        return ResponseEntity.created(location).body(alunoSalvoDTO);
    }

    // Buscar aluno por ID
    @GetMapping("/{id}")
    public ResponseEntity<AlunoResponseDTO> getById(@PathVariable Long id) {
        // --- MUDANÇA: Retorna DTO --- [cite: 27, 52]
        // O service agora busca e mapeia para o DTO.
        // Se não encontrar, o service lançará uma exceção (ex: NoSuchElementException)
        // que será capturada pelo GlobalExceptionHandler (retornando 404) 
        AlunoResponseDTO alunoDTO = alunoService.findById(id); 
        return ResponseEntity.ok(alunoDTO);
    }

    // Listar todos os alunos
    @GetMapping
    public ResponseEntity<List<AlunoResponseDTO>> getAll() {
        // --- MUDANÇA: Retorna Lista de DTOs --- [cite: 52]
        List<AlunoResponseDTO> alunosDTO = alunoService.findAll();
        return ResponseEntity.ok(alunosDTO);
    }

    // Atualizar aluno
    @PutMapping("/{id}")
    public ResponseEntity<Void> update(@PathVariable Long id, @Valid @RequestBody AlunoCreateDTO alunoDTO) {
        // --- MUDANÇA: Recebe DTO --- [cite: 59]
        // O service lida com a lógica de atualização e exceção de "não encontrado" 
        alunoService.update(id, alunoDTO);
        return ResponseEntity.noContent().build(); // 204 No Content
    }

    // Deletar aluno
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        // O service lida com a lógica de deleção e exceção de "não encontrado" 
        alunoService.delete(id);
        return ResponseEntity.noContent().build(); // 204 No Content
    }
}