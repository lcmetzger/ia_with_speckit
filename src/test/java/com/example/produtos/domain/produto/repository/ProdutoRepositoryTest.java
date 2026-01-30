package com.example.produtos.domain.produto.repository;

import com.example.produtos.domain.produto.model.Produto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes de integração para ProdutoRepository.
 * 
 * Testa operações de persistência usando banco de dados em memória.
 */
@DataJpaTest
@ActiveProfiles("test")
class ProdutoRepositoryTest {
    
    @Autowired
    private ProdutoRepository repository;
    
    @Test
    void deveSalvarProduto() {
        // Given
        Produto produto = new Produto();
        produto.setNome("Notebook Dell");
        produto.setPreco(new BigDecimal("3499.99"));
        produto.setQuantidadeEstoque(10);
        
        // When
        Produto salvo = repository.save(produto);
        
        // Then
        assertThat(salvo.getId()).isNotNull();
        assertThat(salvo.getNome()).isEqualTo("Notebook Dell");
    }
    
    @Test
    void deveBuscarProdutoPorNome() {
        // Given
        Produto produto = new Produto();
        produto.setNome("Produto Teste");
        produto.setPreco(new BigDecimal("100.00"));
        produto.setQuantidadeEstoque(5);
        repository.save(produto);
        
        // When
        Optional<Produto> encontrado = repository.findByNome("Produto Teste");
        
        // Then
        assertThat(encontrado).isPresent();
        assertThat(encontrado.get().getNome()).isEqualTo("Produto Teste");
    }
    
    @Test
    void deveVerificarSeProdutoExistePorNome() {
        // Given
        Produto produto = new Produto();
        produto.setNome("Produto Existente");
        produto.setPreco(new BigDecimal("100.00"));
        produto.setQuantidadeEstoque(5);
        repository.save(produto);
        
        // When & Then
        assertThat(repository.existsByNome("Produto Existente")).isTrue();
        assertThat(repository.existsByNome("Produto Inexistente")).isFalse();
    }
}
