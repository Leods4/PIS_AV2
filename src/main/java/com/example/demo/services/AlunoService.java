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
import com.example.demo.models.Aluno; // Para exceção 404
import com.example.demo.repositories.AlunoRepository;
// import java.util.Optional; // <-- Removido

@Service
public class AlunoService {

    @Autowired
    private AlunoRepository alunoRepository;

    // --- MUDANÇA: Injetar o encoder de senha ---
    @Autowired
    private PasswordEncoder passwordEncoder;

    // Criar aluno
    @Transactional
    public AlunoResponseDTO create(AlunoCreateDTO alunoDTO) {
        // Regra da AV1: evitar cadastrar CPF duplicado
        if (alunoRepository.findByCpf(alunoDTO.getCpf()).isPresent()) {
            // Lança a exceção que o @ControllerAdvice irá capturar
            throw new IllegalArgumentException("CPF já cadastrado!");
        }

        // --- MUDANÇA: Mapear DTO para Entidade ---
        Aluno novoAluno = new Aluno();
        novoAluno.setNome(alunoDTO.getNome());
        novoAluno.setCpf(alunoDTO.getCpf());
        novoAluno.setEmail(alunoDTO.getEmail());
        
        // --- MUDANÇA: Criptografar a senha vinda do DTO ---
        novoAluno.setSenha(passwordEncoder.encode(alunoDTO.getSenha()));

        Aluno alunoSalvo = alunoRepository.save(novoAluno);

        // --- MUDANÇA: Retornar DTO de Resposta ---
        return toAlunoResponseDTO(alunoSalvo);
    }

    // Buscar aluno por ID
    @Transactional(readOnly = true)
    public AlunoResponseDTO findById(Long id) {
        // --- MUDANÇA: Lança exceção se não encontrar ---
        Aluno aluno = alunoRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Aluno não encontrado com ID: " + id));
        
        // --- MUDANÇA: Retorna DTO ---
        return toAlunoResponseDTO(aluno);
    }

    // Listar todos
    @Transactional(readOnly = true)
    public List<AlunoResponseDTO> findAll() {
        // --- MUDANÇA: Mapeia a lista de entidades para DTOs ---
        return alunoRepository.findAll().stream()
                .map(this::toAlunoResponseDTO)
                .collect(Collectors.toList());
    }

    // Atualizar aluno
    @Transactional
    public void update(Long id, AlunoCreateDTO alunoDTO) {
        // --- MUDANÇA: Busca entidade ou lança exceção ---
        Aluno alunoExistente = alunoRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Aluno não encontrado com ID: " + id));

        // Preserva a lógica de atualização parcial da AV1
        if (alunoDTO.getNome() != null) {
            alunoExistente.setNome(alunoDTO.getNome());
        }
        if (alunoDTO.getCpf() != null) {
            // Aqui poderia ter uma validação de CPF duplicado (se o CPF mudou)
            alunoExistente.setCpf(alunoDTO.getCpf());
        }
        if (alunoDTO.getEmail() != null) {
            alunoExistente.setEmail(alunoDTO.getEmail());
        }
        
        // --- MUDANÇA: Atualiza a senha se ela for fornecida ---
        if (alunoDTO.getSenha() != null && !alunoDTO.getSenha().isEmpty()) {
            alunoExistente.setSenha(passwordEncoder.encode(alunoDTO.getSenha()));
        }
        
        alunoRepository.save(alunoExistente);
        // Retorna void (controller retorna 204 No Content)
    }

    // Deletar aluno
    @Transactional
    public void delete(Long id) {
        // --- MUDANÇA: Busca primeiro para garantir o 404 ---
        Aluno aluno = alunoRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Aluno não encontrado com ID: " + id));

        // Tenta deletar. Se tiver dependências (FK), o BD lançará
        // DataIntegrityViolationException, que o @ControllerAdvice irá capturar
        alunoRepository.delete(aluno);
    }


    // --- MUDANÇA: Método helper para mapear Entidade -> DTO ---
    // O DTO de resposta omite CPF e Senha, conforme AV2
    private AlunoResponseDTO toAlunoResponseDTO(Aluno aluno) {
        // Supondo que AlunoResponseDTO tenha (id, nome, email)
        // Se a estrutura do DTO for diferente, ajuste aqui.
        AlunoResponseDTO dto = new AlunoResponseDTO();
        dto.setId(aluno.getId());
        dto.setNome(aluno.getNome());
        dto.setEmail(aluno.getEmail());
        return dto;
    }
}