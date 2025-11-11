package com.example.demo.services;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dtos.AlunoCreateDTO;
import com.example.demo.dtos.AlunoResponseDTO;
import com.example.demo.exceptions.DuplicateDataException; // <-- 1. IMPORTAR A NOVA EXCEÇÃO
import com.example.demo.models.Aluno; 
import com.example.demo.repositories.AlunoRepository;


@Service
public class AlunoService {

    @Autowired
    private AlunoRepository alunoRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Criar aluno
    @Transactional
    public AlunoResponseDTO create(AlunoCreateDTO alunoDTO) {
        // Regra da AV1: evitar cadastrar CPF duplicado
        if (alunoRepository.findByCpf(alunoDTO.getCpf()).isPresent()) {
            
            // --- MUDANÇA (AV2 REQUISITO): Lança 409 Conflict ---
            throw new DuplicateDataException("CPF já cadastrado!"); // <-- 2. USAR A NOVA EXCEÇÃO
        }

        // --- MUDANÇA: Mapear DTO para Entidade ---
        Aluno novoAluno = new Aluno();
        novoAluno.setNome(alunoDTO.getNome());
        novoAluno.setCpf(alunoDTO.getCpf());
        novoAluno.setEmail(alunoDTO.getEmail());
        
        novoAluno.setSenha(passwordEncoder.encode(alunoDTO.getSenha()));

        Aluno alunoSalvo = alunoRepository.save(novoAluno);

        return toAlunoResponseDTO(alunoSalvo);
    }

    // ... (o resto do ficheiro AlunoService.java continua igual) ...
    // ... (findById, findAll, update, delete, toAlunoResponseDTO) ...
    @Transactional(readOnly = true)
    public AlunoResponseDTO findById(Long id) {
        Aluno aluno = alunoRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Aluno não encontrado com ID: " + id));
        return toAlunoResponseDTO(aluno);
    }

    @Transactional(readOnly = true)
    public List<AlunoResponseDTO> findAll() {
        return alunoRepository.findAll().stream()
                .map(this::toAlunoResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public void update(Long id, AlunoCreateDTO alunoDTO) {
        Aluno alunoExistente = alunoRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Aluno não encontrado com ID: " + id));

        if (alunoDTO.getNome() != null) {
            alunoExistente.setNome(alunoDTO.getNome());
        }
        if (alunoDTO.getCpf() != null) {
            alunoExistente.setCpf(alunoDTO.getCpf());
        }
        if (alunoDTO.getEmail() != null) {
            alunoExistente.setEmail(alunoDTO.getEmail());
        }
        
        if (alunoDTO.getSenha() != null && !alunoDTO.getSenha().isEmpty()) {
            alunoExistente.setSenha(passwordEncoder.encode(alunoDTO.getSenha()));
        }
        
        alunoRepository.save(alunoExistente);
    }

    @Transactional
    public void delete(Long id) {
        Aluno aluno = alunoRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Aluno não encontrado com ID: " + id));
        alunoRepository.delete(aluno);
    }

    private AlunoResponseDTO toAlunoResponseDTO(Aluno aluno) {
        AlunoResponseDTO dto = new AlunoResponseDTO();
        dto.setId(aluno.getId());
        dto.setNome(aluno.getNome());
        dto.setEmail(aluno.getEmail());
        return dto;
    }
}