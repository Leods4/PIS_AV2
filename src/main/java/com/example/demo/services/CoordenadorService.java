package com.example.demo.services;

import java.util.List;
import java.util.NoSuchElementException; // <-- Adicionado
import java.util.stream.Collectors; // <-- Adicionado

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder; // <-- Adicionado
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // <-- Adicionado

import com.example.demo.dtos.CoordenadorCreateDTO;
import com.example.demo.dtos.CoordenadorResponseDTO;
import com.example.demo.models.Coordenador;
import com.example.demo.repositories.CoordenadorRepository;

@Service
public class CoordenadorService {

    @Autowired
    private CoordenadorRepository coordenadorRepository;

    // --- MUDANÇA: Injetar o encoder de senha ---
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<CoordenadorResponseDTO> findAll() {
        // --- MUDANÇA: Retorna Lista de DTOs ---
        return coordenadorRepository.findAll().stream()
                .map(this::toCoordenadorResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CoordenadorResponseDTO findById(Long id) {
        // --- MUDANÇA: Lança exceção se não encontrar ---
        Coordenador coordenador = coordenadorRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Coordenador não encontrado com ID: " + id));
        
        // --- MUDANÇA: Retorna DTO ---
        return toCoordenadorResponseDTO(coordenador);
    }

    @Transactional
    public CoordenadorResponseDTO save(CoordenadorCreateDTO coordenadorDTO) {
        // Regra de negócio: Email (username) deve ser único
        if (coordenadorRepository.findByEmail(coordenadorDTO.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email já cadastrado!");
        }

        // --- MUDANÇA: Mapeia DTO para Entidade ---
        Coordenador novoCoordenador = new Coordenador();
        novoCoordenador.setNome(coordenadorDTO.getNome());
        novoCoordenador.setEmail(coordenadorDTO.getEmail());
        novoCoordenador.setTelefone(coordenadorDTO.getTelefone());
        
        // --- MUDANÇA: Criptografa a senha ---
        novoCoordenador.setSenha(passwordEncoder.encode(coordenadorDTO.getSenha()));

        Coordenador coordenadorSalvo = coordenadorRepository.save(novoCoordenador);
        
        return toCoordenadorResponseDTO(coordenadorSalvo);
    }

    @Transactional
    public void update(Long id, CoordenadorCreateDTO coordenadorAtualizado) {
        // --- MUDANÇA: Busca ou lança exceção ---
        Coordenador coordenadorExistente = coordenadorRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Coordenador não encontrado com ID: " + id));

        // Mantém lógica de atualização parcial
        if (coordenadorAtualizado.getNome() != null) {
            coordenadorExistente.setNome(coordenadorAtualizado.getNome());
        }
        if (coordenadorAtualizado.getEmail() != null) {
            coordenadorExistente.setEmail(coordenadorAtualizado.getEmail());
        }
        if (coordenadorAtualizado.getTelefone() != null) {
            coordenadorExistente.setTelefone(coordenadorAtualizado.getTelefone());
        }
        
        // --- MUDANÇA: Atualiza a senha se fornecida ---
        if (coordenadorAtualizado.getSenha() != null && !coordenadorAtualizado.getSenha().isEmpty()) {
            coordenadorExistente.setSenha(passwordEncoder.encode(coordenadorAtualizado.getSenha()));
        }

        coordenadorRepository.save(coordenadorExistente);
        // Retorna void (controller retorna 204 No Content)
    }

    @Transactional
    public void deleteById(Long id) {
        // --- MUDANÇA: Lança exceção se não existir ---
        if (!coordenadorRepository.existsById(id)) {
            throw new NoSuchElementException("Coordenador não encontrado com ID: " + id);
        }
        
        // O GlobalExceptionHandler irá capturar DataIntegrityViolationException
        // se o coordenador estiver em uso (ex: por uma Atividade).
        coordenadorRepository.deleteById(id);
    }
    
    // --- MUDANÇA: Helper para mapear Entidade -> DTO ---
    private CoordenadorResponseDTO toCoordenadorResponseDTO(Coordenador coordenador) {
        // O DTO de resposta omite a Senha
        CoordenadorResponseDTO dto = new CoordenadorResponseDTO();
        dto.setId(coordenador.getId());
        dto.setNome(coordenador.getNome());
        dto.setEmail(coordenador.getEmail());
        dto.setTelefone(coordenador.getTelefone());
        return dto;
    }
}