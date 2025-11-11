package com.example.demo.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exceção personalizada para o requisito da AV2 (Aula 08).
 * Retorna HTTP 409 Conflict quando um dado duplicado é inserido.
 */
@ResponseStatus(HttpStatus.CONFLICT) // Define o status HTTP padrão para esta exceção
public class DuplicateDataException extends RuntimeException {
    public DuplicateDataException(String message) {
        super(message);
    }
}