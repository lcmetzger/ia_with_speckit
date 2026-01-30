package com.example.produtos.domain.produto.model;

import com.example.produtos.shared.util.UuidGenerator;
import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entidade de domínio que representa um Produto.
 * 
 * Agregado raiz do contexto de Produtos seguindo DDD.
 * 
 * Regras de negócio:
 * - Nome deve ser único
 * - Preço deve ser maior que zero
 * - Quantidade de estoque não pode ser negativa
 * - Produto é criado como ativo por padrão
 * - Produtos inativos não podem ter estoque reduzido
 */
@Entity
@Table(name = "produtos", 
       uniqueConstraints = @UniqueConstraint(name = "uk_produto_nome", columnNames = "nome"),
       indexes = {
           @Index(name = "idx_produto_ativo", columnList = "ativo"),
           @Index(name = "idx_produto_nome", columnList = "nome")
       })
@EntityListeners(AuditingEntityListener.class)
public class Produto {
    
    @Id
    @Column(length = 36)
    private UUID id;
    
    @Column(nullable = false, length = 100)
    private String nome;
    
    @Column(length = 500)
    private String descricao;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;
    
    @Column(name = "quantidade_estoque", nullable = false)
    private Integer quantidadeEstoque;
    
    @Column(nullable = false)
    private Boolean ativo = true;
    
    @CreatedDate
    @Column(name = "data_criacao", nullable = false, updatable = false)
    private LocalDateTime dataCriacao;
    
    @LastModifiedDate
    @Column(name = "data_atualizacao", nullable = false)
    private LocalDateTime dataAtualizacao;
    
    // Construtores
    public Produto() {
        this.id = UuidGenerator.generate();
        this.ativo = true;
    }
    
    // Getters e Setters
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public String getNome() {
        return nome;
    }
    
    public void setNome(String nome) {
        this.nome = nome;
    }
    
    public String getDescricao() {
        return descricao;
    }
    
    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }
    
    public BigDecimal getPreco() {
        return preco;
    }
    
    public void setPreco(BigDecimal preco) {
        this.preco = preco;
    }
    
    public Integer getQuantidadeEstoque() {
        return quantidadeEstoque;
    }
    
    public void setQuantidadeEstoque(Integer quantidadeEstoque) {
        this.quantidadeEstoque = quantidadeEstoque;
    }
    
    public Boolean getAtivo() {
        return ativo;
    }
    
    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }
    
    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }
    
    public void setDataCriacao(LocalDateTime dataCriacao) {
        this.dataCriacao = dataCriacao;
    }
    
    public LocalDateTime getDataAtualizacao() {
        return dataAtualizacao;
    }
    
    public void setDataAtualizacao(LocalDateTime dataAtualizacao) {
        this.dataAtualizacao = dataAtualizacao;
    }
}
