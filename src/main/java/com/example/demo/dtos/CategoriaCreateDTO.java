package com.example.demo.dtos;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// DTO para criar/atualizar Categoria
public class CategoriaCreateDTO {

    @NotNull
    @NotEmpty
    @Size(min = 2, max = 100)
    private String nome;

    private String descricao; // Opcional

    @NotNull(message = "Carga máxima não pode ser nula")
    private Integer cargaMaxima;

    // Getters e Setters
    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public Integer getCargaMaxima() {
        return cargaMaxima;
    }

    public void setCargaMaxima(Integer cargaMaxima) {
        this.cargaMaxima = cargaMaxima;
    }
}