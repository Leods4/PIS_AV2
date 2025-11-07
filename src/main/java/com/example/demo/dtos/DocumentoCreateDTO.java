package com.example.demo.dtos;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// DTO para criar Documento
public class DocumentoCreateDTO {

    @NotNull(message = "alunoId não pode ser nulo")
    private Long alunoId;

    @NotNull(message = "atividadeId não pode ser nulo")
    private Long atividadeId;

    @NotNull
    @NotEmpty
    @Size(min = 3, max = 255)
    private String nomeArquivo;

    @NotNull
    @NotEmpty
    private String caminho; // (Em uma app real, isso poderia ser o upload do arquivo)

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

    public String getNomeArquivo() {
        return nomeArquivo;
    }

    public void setNomeArquivo(String nomeArquivo) {
        this.nomeArquivo = nomeArquivo;
    }

    public String getCaminho() {
        return caminho;
    }

    public void setCaminho(String caminho) {
        this.caminho = caminho;
    }
}