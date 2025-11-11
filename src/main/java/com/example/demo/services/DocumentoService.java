package com.example.demo.services;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException; // <-- Adicionado
import java.util.stream.Collectors; // <-- Adicionado

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // <-- Adicionado

import com.example.demo.dtos.DocumentoCreateDTO;
import com.example.demo.dtos.DocumentoResponseDTO;
import com.example.demo.dtos.DocumentoUpdateDTO;
import com.example.demo.models.Aluno; // <-- Adicionado
import com.example.demo.models.Atividade; // <-- Adicionado
import com.example.demo.models.Documento;
import com.example.demo.repositories.AlunoRepository; // <-- Adicionado
import com.example.demo.repositories.AtividadeRepository; // <-- Adicionado
import com.example.demo.repositories.DocumentoRepository;

@Service
public class DocumentoService {

    @Autowired
    private DocumentoRepository documentoRepository;

    // --- MUDANÇA: Injetar repositórios necessários ---
    @Autowired
    private AlunoRepository alunoRepository;

    @Autowired
    private AtividadeRepository atividadeRepository;

    @Transactional
    public DocumentoResponseDTO create(DocumentoCreateDTO documentoDTO) {
        // --- MUDANÇA: Lógica de DTO implementada (conforme AV2) ---
        Aluno aluno = alunoRepository.findById(documentoDTO.getAlunoId())
                .orElseThrow(() -> new NoSuchElementException("Aluno não encontrado com ID: " + documentoDTO.getAlunoId()));

        Atividade atividade = atividadeRepository.findById(documentoDTO.getAtividadeId())
                .orElseThrow(() -> new NoSuchElementException("Atividade não encontrada com ID: " + documentoDTO.getAtividadeId()));

        Documento novoDocumento = new Documento();
        novoDocumento.setNomeArquivo(documentoDTO.getNomeArquivo());
        novoDocumento.setCaminho(documentoDTO.getCaminho());
        novoDocumento.setAluno(aluno);
        novoDocumento.setAtividade(atividade);

        // --- MUDANÇA: Lógica da AV1 mantida ---
        novoDocumento.setStatus("PENDENTE");
        novoDocumento.setDataEnvio(LocalDate.now());

        Documento docSalvo = documentoRepository.save(novoDocumento);

        return toDocumentoResponseDTO(docSalvo);
    }

    // Buscar documento por ID
    @Transactional(readOnly = true)
    public DocumentoResponseDTO getById(Long id) {
        // --- MUDANÇA: Lança exceção se não encontrar ---
        Documento documento = documentoRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Documento não encontrado com ID: " + id));
        
        return toDocumentoResponseDTO(documento);
    }

    // Listar todos os documentos
    @Transactional(readOnly = true)
    public List<DocumentoResponseDTO> getAll() {
        // --- MUDANÇA: Retorna Lista de DTOs ---
        return documentoRepository.findAll().stream()
                .map(this::toDocumentoResponseDTO)
                .collect(Collectors.toList());
    }

    // Atualizar documento (status e observação)
    @Transactional
    public void update(Long id, DocumentoUpdateDTO documentoAtualizado) {
        // --- MUDANÇA: Recebe DTO, busca ou lança exceção ---
        Documento doc = documentoRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Documento não encontrado com ID: " + id));

        // Mantém lógica de atualização parcial da AV1
        if (documentoAtualizado.getStatus() != null) {
            doc.setStatus(documentoAtualizado.getStatus());
        }
        if (documentoAtualizado.getObservacao() != null) {
            doc.setObservacao(documentoAtualizado.getObservacao());
        }
        
        // (Opcional: O update poderia receber o Coordenador autenticado e associá-lo)
        
        documentoRepository.save(doc);
        // Retorna void (controller retorna 204 No Content)
    }

    // Deletar documento
    @Transactional
    public void delete(Long id) {
        // --- MUDANÇA: Lança exceção se não existir ---
        if (!documentoRepository.existsById(id)) {
            throw new NoSuchElementException("Documento não encontrado com ID: " + id);
        }
        documentoRepository.deleteById(id);
    }

    // --- Métodos relacionais também retornam DTOs ---

    @Transactional(readOnly = true)
    public List<DocumentoResponseDTO> getByAlunoId(Long alunoId) {
        return documentoRepository.findByAluno_Id(alunoId).stream()
                .map(this::toDocumentoResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<DocumentoResponseDTO> getByAtividadeId(Long atividadeId) {
        return documentoRepository.findByAtividade_Id(atividadeId).stream()
                .map(this::toDocumentoResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<DocumentoResponseDTO> getByCoordenadorId(Long coordenadorId) {
        return documentoRepository.findByCoordenador_Id(coordenadorId).stream()
                .map(this::toDocumentoResponseDTO)
                .collect(Collectors.toList());
    }

    // --- MUDANÇA: Helper para mapear Entidade -> DTO ---
    private DocumentoResponseDTO toDocumentoResponseDTO(Documento doc) {
        DocumentoResponseDTO dto = new DocumentoResponseDTO();
        dto.setId(doc.getId());
        dto.setNomeArquivo(doc.getNomeArquivo());
        dto.setCaminho(doc.getCaminho());
        dto.setDataEnvio(doc.getDataEnvio());
        dto.setStatus(doc.getStatus());
        dto.setObservacao(doc.getObservacao());
        
        // Inclui IDs das relações
        dto.setAlunoId(doc.getAluno().getId());
        dto.setAtividadeId(doc.getAtividade().getId());
        if (doc.getCoordenador() != null) {
            dto.setCoordenadorId(doc.getCoordenador().getId());
        }
        
        return dto;
    }
}