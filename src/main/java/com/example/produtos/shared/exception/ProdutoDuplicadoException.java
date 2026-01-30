package com.example.produtos.shared.exception;

import java.util.UUID;

/**
 * Exceção lançada quando tenta-se criar ou atualizar um produto com nome que já existe.
 */
public class ProdutoDuplicadoException extends RuntimeException {
    
    public ProdutoDuplicadoException(String message) {
        super(message);
    }
    
    public ProdutoDuplicadoException(String nome, UUID idExistente) {
        super("Produto com nome '" + nome + "' já existe (ID: " + idExistente + ")");
    }
}
