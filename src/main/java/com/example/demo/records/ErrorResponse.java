package com.example.demo.records; // Ou o pacote que preferir, ex: dtos

// Esta classe (ou record) é usada para padronizar o JSON de erro
public record ErrorResponse(int status, String error, String message) {
}