package com.example.demo.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

// DTO para receber credenciais de login
public class LoginDTO {

    @NotNull
    @NotEmpty
    @Email
    private String email; // O 'username' que definimos nos models (Aluno/Coordenador)

    @NotNull
    @NotEmpty
    private String senha;

    // Getters e Setters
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