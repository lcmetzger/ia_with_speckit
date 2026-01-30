package com.example.produtos.infrastructure.web.exception;

/**
 * Exceção lançada quando um UUID inválido é fornecido em parâmetros de path.
 */
public class InvalidUuidException extends RuntimeException {
    
    public InvalidUuidException(String message) {
        super(message);
    }
    
    public InvalidUuidException(String value, String field) {
        super("Valor inválido para " + field + ": '" + value + "'. Esperado formato UUID.");
    }
}
