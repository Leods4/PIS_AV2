package com.example.demo.exceptions; // É uma boa prática criar um pacote 'exceptions'

import java.util.NoSuchElementException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;

import com.example.demo.records.ErrorResponse; // Importa o record que criamos

/**
 * Classe Global Exception Handler.
 * Captura exceções lançadas pelos services e as converte em respostas
 * HTTP JSON padronizadas.
 * Substitui os blocos try-catch nos controllers. [cite: 15]
 */
@ControllerAdvice // 
public class GlobalExceptionHandler {

    /**
     * Captura exceções de "Não Encontrado" (ex: findById).
     * Converte para HTTP 404 Not Found. 
     */
    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<ErrorResponse> handleNoSuchElementException(NoSuchElementException ex, WebRequest request) {
        ErrorResponse errorResponse = new ErrorResponse(
            HttpStatus.NOT_FOUND.value(),
            HttpStatus.NOT_FOUND.getReasonPhrase(),
            ex.getMessage() // A mensagem virá do service (ex: "Aluno não encontrado com ID: 5")
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }

    /**
     * Captura exceções de argumentos ilegais (ex: validação de CPF duplicado).
     * Converte para HTTP 400 Bad Request. 
     * Este é o handler que substitui o try-catch no AlunoController.create [cite: 38]
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgumentException(IllegalArgumentException ex, WebRequest request) {
        ErrorResponse errorResponse = new ErrorResponse(
            HttpStatus.BAD_REQUEST.value(),
            HttpStatus.BAD_REQUEST.getReasonPhrase(),
            ex.getMessage() // A mensagem virá do service (ex: "CPF já cadastrado!")
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    /**
     * Captura exceções de violação de integridade do banco (ex: FK constraint, Unique constraint).
     * Converte para HTTP 400 Bad Request. 
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolationException(DataIntegrityViolationException ex, WebRequest request) {
        ErrorResponse errorResponse = new ErrorResponse(
            HttpStatus.BAD_REQUEST.value(),
            HttpStatus.BAD_REQUEST.getReasonPhrase(),
            "Violação de integridade de dados: O recurso não pode ser alterado ou excluído pois está em uso."
            // Pode-se customizar a mensagem se quiser extrair detalhes do ex.getMessage()
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    /**
     * (Opcional, mas recomendado)
     * Captura genérica para qualquer outra exceção não tratada.
     * Converte para HTTP 500 Internal Server Error.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGlobalException(Exception ex, WebRequest request) {
        ErrorResponse errorResponse = new ErrorResponse(
            HttpStatus.INTERNAL_SERVER_ERROR.value(),
            HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(),
            "Ocorreu um erro interno no servidor: " + ex.getMessage()
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }
    
    // NOTA: Futuramente, pode-se adicionar um handler para
    // MethodArgumentNotValidException, que captura erros de validação (@Valid) dos DTOs.

    @ExceptionHandler(DuplicateDataException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateDataException(DuplicateDataException ex, WebRequest request) {
        ErrorResponse errorResponse = new ErrorResponse(
            HttpStatus.CONFLICT.value(),
            HttpStatus.CONFLICT.getReasonPhrase(),
            ex.getMessage()
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
    }
}