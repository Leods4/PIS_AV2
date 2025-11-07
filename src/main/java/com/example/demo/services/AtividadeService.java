package com.example.demo.services;

import java.util.List;
import java.util.NoSuchElementException; // <-- Adicionado
import java.util.stream.Collectors; // <-- Adicionado

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // <-- Adicionado

import com.example.demo.dtos.AtividadeCreateDTO;
import com.example.demo.dtos.AtividadeResponseDTO;
import com.example.demo.models.Atividade;
import com.example.demo.models.Categoria; // <-- Adicionado
import com.example.demo.models.Coordenador; // <-- Adicionado
import com.example.demo.repositories.AtividadeRepository;
import com.example.demo.repositories.CategoriaRepository; // <-- Adicionado
import com.example.demo.repositories.CoordenadorRepository; // <-- Adicionado


@Service
public class AtividadeService {

    @Autowired
    private AtividadeRepository atividadeRepository;

    // --- MUDANÇA: Injetar repositórios necessários ---
    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private CoordenadorRepository coordenadorRepository;

    @Transactional
    public AtividadeResponseDTO create(AtividadeCreateDTO atividadeDTO) {
        // --- MUDANÇA: Lógica de DTO implementada (conforme AV2) ---
        // Busca as entidades relacionadas a partir dos IDs do DTO
        Categoria categoria = categoriaRepository.findById(atividadeDTO.getCategoriaId())
                .orElseThrow(() -> new NoSuchElementException("Categoria não encontrada com ID: " + atividadeDTO.getCategoriaId()));
        
        Coordenador coordenador = coordenadorRepository.findById(atividadeDTO.getCoordenadorId())
                .orElseThrow(() -> new NoSuchElementException("Coordenador não encontrado com ID: " + atividadeDTO.getCoordenadorId()));

        // Mapeia DTO para a entidade
        Atividade novaAtividade = new Atividade();
        novaAtividade.setNome(atividadeDTO.getNome());
        novaAtividade.setDescricao(atividadeDTO.getDescricao());
        novaAtividade.setCargaHoraria(atividadeDTO.getCargaHoraria());
        novaAtividade.setDataInicio(atividadeDTO.getDataInicio());
        novaAtividade.setDataFim(atividadeDTO.getDataFim());
        novaAtividade.setCategoria(categoria); // Associa a entidade encontrada
        novaAtividade.setCoordenador(coordenador); // Associa a entidade encontrada

        Atividade atividadeSalva = atividadeRepository.save(novaAtividade);
        
        // Retorna o DTO de resposta
        return toAtividadeResponseDTO(atividadeSalva);
    }

    @Transactional(readOnly = true)
    public List<AtividadeResponseDTO> getAll() {
        // --- MUDANÇA: Mapeia lista de entidade para lista de DTO ---
        return atividadeRepository.findAll().stream()
                .map(this::toAtividadeResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public AtividadeResponseDTO getById(Long id) {
        // --- MUDANÇA: Lança exceção se não encontrar ---
        Atividade atividade = atividadeRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Atividade não encontrada com ID: " + id));
        return toAtividadeResponseDTO(atividade);
    }

    @Transactional
    public void update(Long id, AtividadeCreateDTO dadosAtualizados) {
        // --- MUDANÇA: Busca entidade ou lança exceção ---
        Atividade atividadeExistente = atividadeRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Atividade não encontrada com ID: " + id));

        // Mantém a lógica de atualização parcial da AV1
        if (dadosAtualizados.getNome() != null) {
            atividadeExistente.setNome(dadosAtualizados.getNome());
        }
        if (dadosAtualizados.getDescricao() != null) {
            atividadeExistente.setDescricao(dadosAtualizados.getDescricao());
        }
        if (dadosAtualizados.getCargaHoraria() != null) {
            atividadeExistente.setCargaHoraria(dadosAtualizados.getCargaHoraria());
        }
        if (dadosAtualizados.getDataInicio() != null) {
            atividadeExistente.setDataInicio(dadosAtualizados.getDataInicio());
        }
        if (dadosAtualizados.getDataFim() != null) {
            atividadeExistente.setDataFim(dadosAtualizados.getDataFim());
        }
        
        // Lógica para atualizar Categoria/Coordenador (se permitido)
        // Por ora, mantemos a lógica original de não atualizar relacionamentos no update

        atividadeRepository.save(atividadeExistente);
        // Retorna void (controller retorna 204 No Content)
    }

    @Transactional
    public void delete(Long id) {
        // --- MUDANÇA: Lança exceção se não existir ---
        if (!atividadeRepository.existsById(id)) {
            throw new NoSuchElementException("Atividade não encontrada com ID: " + id);
        }
        // O GlobalExceptionHandler irá capturar DataIntegrityViolationException
        // caso a atividade esteja em uso (ex: por uma Inscrição).
        atividadeRepository.deleteById(id);
    }

    // --- Métodos relacionais também retornam DTOs ---

    @Transactional(readOnly = true)
    public List<AtividadeResponseDTO> getByCategoriaId(Long categoriaId) {
        return atividadeRepository.findByCategoria_Id(categoriaId).stream()
                .map(this::toAtividadeResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<AtividadeResponseDTO> getByCoordenadorId(Long coordenadorId) {
        return atividadeRepository.findByCoordenador_Id(coordenadorId).stream()
                .map(this::toAtividadeResponseDTO)
                .collect(Collectors.toList());
    }

    // --- MUDANÇA: Helper para mapear Entidade -> DTO ---
    private AtividadeResponseDTO toAtividadeResponseDTO(Atividade atividade) {
        AtividadeResponseDTO dto = new AtividadeResponseDTO();
        dto.setId(atividade.getId());
        dto.setNome(atividade.getNome());
        dto.setDescricao(atividade.getDescricao());
        dto.setCargaHoraria(atividade.getCargaHoraria());
        dto.setDataInicio(atividade.getDataInicio());
        dto.setDataFim(atividade.getDataFim());
        
        // Assumindo que o DTO de resposta deve conter os IDs das relações
        if (atividade.getCategoria() != null) {
            dto.setCategoriaId(atividade.getCategoria().getId());
        }
        if (atividade.getCoordenador() != null) {
            dto.setCoordenadorId(atividade.getCoordenador().getId());
        }
        
        return dto;
    }
}