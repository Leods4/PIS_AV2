package com.example.demo.dtos;

// DTO para retornar o token JWT após o login
public class TokenDTO {

    private String token;

    public TokenDTO(String token) {
        this.token = token;
    }

    // Getter e Setter
    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }
}