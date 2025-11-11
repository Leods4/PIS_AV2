package com.example.demo.services;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dtos.CoordenadorCreateDTO;
import com.example.demo.dtos.CoordenadorResponseDTO;
import com.example.demo.exceptions.DuplicateDataException; // <-- 1. IMPORTAR A NOVA EXCEÇÃO
import com.example.demo.models.Coordenador;
import com.example.demo.repositories.CoordenadorRepository;

@Service
public class CoordenadorService {

    @Autowired
    private CoordenadorRepository coordenadorRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<CoordenadorResponseDTO> findAll() {
        return coordenadorRepository.findAll().stream()
                .map(this::toCoordenadorResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CoordenadorResponseDTO findById(Long id) {
        Coordenador coordenador = coordenadorRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Coordenador não encontrado com ID: " + id));
        return toCoordenadorResponseDTO(coordenador);
    }

    @Transactional
    public CoordenadorResponseDTO save(CoordenadorCreateDTO coordenadorDTO) {
        // Regra de negócio: Email (username) deve ser único
        if (coordenadorRepository.findByEmail(coordenadorDTO.getEmail()).isPresent()) {
            // --- MUDANÇA (AV2 REQUISITO): Lança 409 Conflict ---
            throw new DuplicateDataException("Email já cadastrado!"); // <-- 2. USAR A NOVA EXCEÇÃO
        }

        Coordenador novoCoordenador = new Coordenador();
        novoCoordenador.setNome(coordenadorDTO.getNome());
        novoCoordenador.setEmail(coordenadorDTO.getEmail());
        novoCoordenador.setTelefone(coordenadorDTO.getTelefone());
        
        novoCoordenador.setSenha(passwordEncoder.encode(coordenadorDTO.getSenha()));

        Coordenador coordenadorSalvo = coordenadorRepository.save(novoCoordenador);
        
        return toCoordenadorResponseDTO(coordenadorSalvo);
    }

    // ... (o resto do ficheiro CoordenadorService.java continua igual) ...
    // ... (update, deleteById, toCoordenadorResponseDTO) ...
    @Transactional
    public void update(Long id, CoordenadorCreateDTO coordenadorAtualizado) {
        Coordenador coordenadorExistente = coordenadorRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Coordenador não encontrado com ID: " + id));

        if (coordenadorAtualizado.getNome() != null) {
            coordenadorExistente.setNome(coordenadorAtualizado.getNome());
        }
        if (coordenadorAtualizado.getEmail() != null) {
            coordenadorExistente.setEmail(coordenadorAtualizado.getEmail());
        }
        if (coordenadorAtualizado.getTelefone() != null) {
            coordenadorExistente.setTelefone(coordenadorAtualizado.getTelefone());
        }
        
        if (coordenadorAtualizado.getSenha() != null && !coordenadorAtualizado.getSenha().isEmpty()) {
            coordenadorExistente.setSenha(passwordEncoder.encode(coordenadorAtualizado.getSenha()));
        }

        coordenadorRepository.save(coordenadorExistente);
    }

    @Transactional
    public void deleteById(Long id) {
        if (!coordenadorRepository.existsById(id)) {
            throw new NoSuchElementException("Coordenador não encontrado com ID: " + id);
        }
        coordenadorRepository.deleteById(id);
    }
    
    private CoordenadorResponseDTO toCoordenadorResponseDTO(Coordenador coordenador) {
        CoordenadorResponseDTO dto = new CoordenadorResponseDTO();
        dto.setId(coordenador.getId());
        dto.setNome(coordenador.getNome());
        dto.setEmail(coordenador.getEmail());
        dto.setTelefone(coordenador.getTelefone());
        return dto;
    }
}