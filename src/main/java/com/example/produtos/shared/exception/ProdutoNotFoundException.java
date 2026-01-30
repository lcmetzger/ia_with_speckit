package com.example.produtos.shared.exception;

import java.util.UUID;

/**
 * Exceção lançada quando um produto não é encontrado no sistema.
 */
public class ProdutoNotFoundException extends RuntimeException {
    
    public ProdutoNotFoundException(String message) {
        super(message);
    }
    
    public ProdutoNotFoundException(UUID id) {
        super("Produto com ID " + id + " não encontrado");
    }
}
