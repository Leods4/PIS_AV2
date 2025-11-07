package com.example.demo.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// DTO para criar ou atualizar um Aluno
public class AlunoCreateDTO {

    @NotNull
    @NotEmpty
    @Size(min = 2, max = 100)
    private String nome;

    @NotNull
    @NotEmpty
    @Size(min = 11, max = 11)
    private String cpf;

    @NotNull
    @NotEmpty
    @Email
    @Size(min = 5, max = 100)
    private String email;

    @NotNull
    @NotEmpty
    @Size(min = 8, max = 60) // Senha em texto puro (será criptografada no Service)
    private String senha;

    // Getters e Setters
    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }
}