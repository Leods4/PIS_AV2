package com.example.demo.dtos;

import jakarta.validation.constraints.NotNull;

// DTO para criar Inscricao
public class InscricaoCreateDTO {

    @NotNull(message = "alunoId não pode ser nulo")
    private Long alunoId;

    @NotNull(message = "atividadeId não pode ser nulo")
    private Long atividadeId;

    // Getters e Setters
    public Long getAlunoId() {
        return alunoId;
    }

    public void setAlunoId(Long alunoId) {
        this.alunoId = alunoId;
    }

    public Long getAtividadeId() {
        return atividadeId;
    }

    public void setAtividadeId(Long atividadeId) {
        this.atividadeId = atividadeId;
    }
}