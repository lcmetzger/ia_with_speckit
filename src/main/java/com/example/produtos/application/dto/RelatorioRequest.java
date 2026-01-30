package com.example.produtos.application.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * DTO para solicitar geração de relatório de produtos.
 * 
 * Campos opcionais permitem filtros flexíveis.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RelatorioRequest {
    
    /**
     * Filtro por status ativo/inativo.
     * - true: apenas produtos ativos
     * - false: apenas produtos inativos
     * - null: todos os produtos
     */
    private Boolean ativo;
    
    public Boolean getAtivo() {
        return ativo;
    }
    
    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }
}
