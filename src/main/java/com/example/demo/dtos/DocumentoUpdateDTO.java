package com.example.demo.dtos;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

// DTO para atualizar Status/Observação de um Documento (pelo Coordenador)
public class DocumentoUpdateDTO {

    @NotNull
    @NotEmpty
    private String status; // Ex: APROVADO, REPROVADO

    private String observacao; // Opcional

    // Getters e Setters
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }
}