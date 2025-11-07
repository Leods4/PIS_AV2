package com.example.demo.dtos;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

// DTO para atualizar Status de uma Inscricao (pelo Coordenador)
public class InscricaoUpdateStatusDTO {

    @NotNull
    @NotEmpty
    private String status; // Ex: APROVADO, REPROVADO

    // Getters e Setters
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}