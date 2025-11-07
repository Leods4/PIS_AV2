package com.example.demo.services;

import java.util.List;
import java.util.NoSuchElementException; // <-- Adicionado
import java.util.stream.Collectors; // <-- Adicionado

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // <-- Adicionado

import com.example.demo.dtos.CategoriaCreateDTO;
import com.example.demo.dtos.CategoriaResponseDTO;
import com.example.demo.models.Categoria;
import com.example.demo.repositories.CategoriaRepository;

@Service
public class CategoriaService {

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Transactional
    public CategoriaResponseDTO create(CategoriaCreateDTO categoriaDTO) {
        // --- MUDANÇA: Mapeia DTO de entrada para Entidade ---
        Categoria novaCategoria = new Categoria();
        novaCategoria.setNome(categoriaDTO.getNome());
        novaCategoria.setDescricao(categoriaDTO.getDescricao());
        novaCategoria.setCargaMaxima(categoriaDTO.getCargaMaxima());
        
        Categoria categoriaSalva = categoriaRepository.save(novaCategoria);
        
        // --- MUDANÇA: Retorna DTO de Resposta ---
        return toCategoriaResponseDTO(categoriaSalva);
    }

    @Transactional(readOnly = true)
    public CategoriaResponseDTO getById(Long id) {
        // --- MUDANÇA: Lança exceção se não encontrar ---
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Categoria não encontrada com ID: " + id));
        
        return toCategoriaResponseDTO(categoria);
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponseDTO> getAll() {
        // --- MUDANÇA: Retorna lista de DTOs ---
        return categoriaRepository.findAll().stream()
                .map(this::toCategoriaResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public void update(Long id, CategoriaCreateDTO categoriaAtualizada) {
        // --- MUDANÇA: Busca ou lança exceção ---
        Categoria categoriaExistente = categoriaRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Categoria não encontrada com ID: " + id));

        // Mantém lógica de atualização parcial
        if (categoriaAtualizada.getNome() != null) {
            categoriaExistente.setNome(categoriaAtualizada.getNome());
        }
        if (categoriaAtualizada.getDescricao() != null) {
            categoriaExistente.setDescricao(categoriaAtualizada.getDescricao());
        }
        if (categoriaAtualizada.getCargaMaxima() != null) {
            categoriaExistente.setCargaMaxima(categoriaAtualizada.getCargaMaxima());
        }
        
        categoriaRepository.save(categoriaExistente);
        // Retorna void (controller retorna 204 No Content)
    }

    @Transactional
    public void delete(Long id) {
        // --- MUDANÇA: Lança exceção se não existir ---
        if (!categoriaRepository.existsById(id)) {
            throw new NoSuchElementException("Categoria não encontrada com ID: " + id);
        }
        
        // O GlobalExceptionHandler irá capturar DataIntegrityViolationException
        // se a categoria estiver em uso (ex: por uma Atividade).
        categoriaRepository.deleteById(id);
    }
    
    // --- MUDANÇA: Helper para mapear Entidade -> DTO ---
    private CategoriaResponseDTO toCategoriaResponseDTO(Categoria categoria) {
        CategoriaResponseDTO dto = new CategoriaResponseDTO();
        dto.setId(categoria.getId());
        dto.setNome(categoria.getNome());
        dto.setDescricao(categoria.getDescricao());
        dto.setCargaMaxima(categoria.getCargaMaxima());
        return dto;
    }
}