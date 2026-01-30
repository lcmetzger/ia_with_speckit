package com.example.produtos.application.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.hateoas.RepresentationModel;

import java.math.BigDecimal;

/**
 * DTO para respostas de aumento de preços em massa com suporte a HATEOAS.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AumentoPrecoResponse extends RepresentationModel<AumentoPrecoResponse> {
    
    private Long totalProdutosAtualizados;
    private BigDecimal percentualAplicado;
    private String mensagem;
    
    // Construtores
    public AumentoPrecoResponse() {
    }
    
    // Getters e Setters
    public Long getTotalProdutosAtualizados() {
        return totalProdutosAtualizados;
    }
    
    public void setTotalProdutosAtualizados(Long totalProdutosAtualizados) {
        this.totalProdutosAtualizados = totalProdutosAtualizados;
    }
    
    public BigDecimal getPercentualAplicado() {
        return percentualAplicado;
    }
    
    public void setPercentualAplicado(BigDecimal percentualAplicado) {
        this.percentualAplicado = percentualAplicado;
    }
    
    public String getMensagem() {
        return mensagem;
    }
    
    public void setMensagem(String mensagem) {
        this.mensagem = mensagem;
    }
}
