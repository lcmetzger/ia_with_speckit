package com.example.produtos.shared.exception;

/**
 * Exceção lançada quando um relatório não é encontrado.
 */
public class RelatorioNotFoundException extends RuntimeException {
    
    public RelatorioNotFoundException(String message) {
        super(message);
    }
    
    public RelatorioNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
