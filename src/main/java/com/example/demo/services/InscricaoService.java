package com.example.demo.services;

import java.time.LocalDate; // <-- Adicionado
import java.util.List;
import java.util.NoSuchElementException; // <-- Adicionado
import java.util.stream.Collectors; // <-- Adicionado

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // <-- Adicionado

import com.example.demo.dtos.InscricaoCreateDTO;
import com.example.demo.dtos.InscricaoResponseDTO;
import com.example.demo.dtos.InscricaoUpdateStatusDTO;
import com.example.demo.models.Aluno; // <-- Adicionado
import com.example.demo.models.Atividade; // <-- Adicionado
import com.example.demo.models.Inscricao;
import com.example.demo.repositories.AlunoRepository; // <-- Adicionado
import com.example.demo.repositories.AtividadeRepository; // <-- Adicionado
import com.example.demo.repositories.InscricaoRepository;

@Service
public class InscricaoService {

    @Autowired
    private InscricaoRepository inscricaoRepository;

    // --- MUDANÇA: Injetar repositórios necessários ---
    @Autowired
    private AlunoRepository alunoRepository;

    @Autowired
    private AtividadeRepository atividadeRepository;

    @Transactional(readOnly = true)
    public List<InscricaoResponseDTO> findAll() {
        // --- MUDANÇA: Retorna Lista de DTOs ---
        return inscricaoRepository.findAll().stream()
                .map(this::toInscricaoResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public InscricaoResponseDTO findById(Long id) {
        // --- MUDANÇA: Lança exceção se não encontrar ---
        Inscricao inscricao = inscricaoRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Inscrição não encontrada com ID: " + id));
        
        return toInscricaoResponseDTO(inscricao);
    }

    @Transactional
    public InscricaoResponseDTO save(InscricaoCreateDTO inscricaoDTO) {
        // --- MUDANÇA: Lógica de DTO implementada (conforme AV2) ---
        Aluno aluno = alunoRepository.findById(inscricaoDTO.getAlunoId())
                .orElseThrow(() -> new NoSuchElementException("Aluno não encontrado com ID: " + inscricaoDTO.getAlunoId()));

        Atividade atividade = atividadeRepository.findById(inscricaoDTO.getAtividadeId())
                .orElseThrow(() -> new NoSuchElementException("Atividade não encontrada com ID: " + inscricaoDTO.getAtividadeId()));

        Inscricao novaInscricao = new Inscricao();
        novaInscricao.setAluno(aluno);
        novaInscricao.setAtividade(atividade);
        
        // --- MUDANÇA: Lógica da AV1 mantida ---
        novaInscricao.setDataInscricao(LocalDate.now());
        // O status "PENDENTE" é definido automaticamente pelo construtor de Inscricao

        Inscricao inscricaoSalva = inscricaoRepository.save(novaInscricao);

        return toInscricaoResponseDTO(inscricaoSalva);
    }

    @Transactional
    public void updateStatus(Long id, InscricaoUpdateStatusDTO statusDTO) {
        // --- MUDANÇA: Recebe DTO, busca ou lança exceção ---
        Inscricao inscricaoExistente = inscricaoRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Inscrição não encontrada com ID: " + id));
        
        inscricaoExistente.setStatus(statusDTO.getStatus());
        
        inscricaoRepository.save(inscricaoExistente);
        // Retorna void (controller retorna 204 No Content)
    }

    @Transactional
    public void deleteById(Long id) {
        // --- MUDANÇA: Lança exceção se não existir ---
        if (!inscricaoRepository.existsById(id)) {
            throw new NoSuchElementException("Inscrição não encontrada com ID: " + id);
        }
        inscricaoRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<InscricaoResponseDTO> findByAtividadeId(Long atividadeId) {
        // --- MUDANÇA: Retorna Lista de DTOs ---
        return inscricaoRepository.findByAtividade_Id(atividadeId).stream()
                .map(this::toInscricaoResponseDTO)
                .collect(Collectors.toList());
    }
    
    // --- MUDANÇA: Helper para mapear Entidade -> DTO ---
    private InscricaoResponseDTO toInscricaoResponseDTO(Inscricao inscricao) {
        InscricaoResponseDTO dto = new InscricaoResponseDTO();
        dto.setId(inscricao.getId());
        dto.setDataInscricao(inscricao.getDataInscricao());
        dto.setStatus(inscricao.getStatus());
        dto.setAlunoId(inscricao.getAluno().getId());
        dto.setAtividadeId(inscricao.getAtividade().getId());
        return dto;
    }
}