package com.example.produtos.domain.produto.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Testes unitários para a entidade Produto.
 * 
 * Testa validações de domínio e regras de negócio.
 */
@DisplayName("Produto Entity Tests")
class ProdutoTest {
    
    @Test
    @DisplayName("Deve criar produto válido com todos os campos obrigatórios")
    void deveCriarProdutoValido() {
        // Given
        String nome = "Notebook Dell";
        BigDecimal preco = new BigDecimal("3499.99");
        Integer quantidadeEstoque = 10;
        
        // When
        Produto produto = new Produto();
        produto.setNome(nome);
        produto.setPreco(preco);
        produto.setQuantidadeEstoque(quantidadeEstoque);
        produto.setAtivo(true);
        
        // Then
        assertThat(produto.getNome()).isEqualTo(nome);
        assertThat(produto.getPreco()).isEqualByComparingTo(preco);
        assertThat(produto.getQuantidadeEstoque()).isEqualTo(quantidadeEstoque);
        assertThat(produto.getAtivo()).isTrue();
    }
    
    @Test
    @DisplayName("Deve criar produto como ativo por padrão")
    void deveCriarProdutoComoAtivoPorPadrao() {
        // Given & When
        Produto produto = new Produto();
        produto.setNome("Produto Teste");
        produto.setPreco(new BigDecimal("100.00"));
        produto.setQuantidadeEstoque(5);
        
        // Then
        assertThat(produto.getAtivo()).isTrue();
    }
    
    @Test
    @DisplayName("Deve permitir produto com estoque zero")
    void devePermitirProdutoComEstoqueZero() {
        // Given & When
        Produto produto = new Produto();
        produto.setNome("Produto Teste");
        produto.setPreco(new BigDecimal("100.00"));
        produto.setQuantidadeEstoque(0);
        
        // Then
        assertThat(produto.getQuantidadeEstoque()).isEqualTo(0);
        assertThat(produto.getAtivo()).isTrue(); // Pode estar ativo mesmo com estoque zero
    }
    
    @Test
    @DisplayName("Deve permitir definir data de criação e atualização manualmente")
    void devePermitirDefinirDatas() {
        // Given
        Produto produto = new Produto();
        produto.setNome("Produto Teste");
        produto.setPreco(new BigDecimal("100.00"));
        produto.setQuantidadeEstoque(10);
        
        LocalDateTime agora = LocalDateTime.now();
        produto.setDataCriacao(agora);
        produto.setDataAtualizacao(agora);
        
        // Then
        assertThat(produto.getDataCriacao()).isNotNull();
        assertThat(produto.getDataAtualizacao()).isNotNull();
    }
}
