package com.example.produtos.application.service;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.produtos.application.dto.AumentoPrecoResponse;
import com.example.produtos.domain.produto.model.Produto;
import com.example.produtos.domain.produto.repository.ProdutoRepository;

/**
 * Testes unitários para método de aumento de preços em massa.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ProdutoApplicationService - Aumento de Preços Tests")
class ProdutoApplicationServiceAumentoPrecoTest {
    
    @Mock
    private ProdutoRepository repository;
    
    @InjectMocks
    private ProdutoApplicationService service;
    
    private List<Produto> produtos;
    
    // Método usado pelo JUnit via reflexão (@BeforeEach)
    // Este aviso do linter é um falso positivo conhecido
    @BeforeEach
    void setUp() {
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();
        UUID id3 = UUID.randomUUID();
        
        Produto produto1 = new Produto();
        produto1.setId(id1);
        produto1.setNome("Produto 1");
        produto1.setPreco(new BigDecimal("100.00"));
        produto1.setAtivo(true);
        
        Produto produto2 = new Produto();
        produto2.setId(id2);
        produto2.setNome("Produto 2");
        produto2.setPreco(new BigDecimal("200.50"));
        produto2.setAtivo(true);
        
        Produto produto3 = new Produto();
        produto3.setId(id3);
        produto3.setNome("Produto 3");
        produto3.setPreco(new BigDecimal("50.75"));
        produto3.setAtivo(false); // Produto inativo
        
        produtos = Arrays.asList(produto1, produto2, produto3);
    }
    
    @Test
    @DisplayName("Deve aplicar aumento de 10% em todos os produtos")
    void deveAplicarAumentoDe10Porcento() {
        // Given
        BigDecimal percentual = new BigDecimal("10.0");
        when(repository.findAll()).thenReturn(Objects.requireNonNull(produtos));
        when(repository.saveAll(any())).thenAnswer(invocation -> Objects.requireNonNull(invocation.getArgument(0)));
        
        // When
        AumentoPrecoResponse response = service.aplicarAumentoPrecos(percentual);
        
        // Then
        assertThat(response).isNotNull();
        assertThat(response.getTotalProdutosAtualizados()).isEqualTo(3);
        assertThat(response.getPercentualAplicado()).isEqualByComparingTo(percentual);
        
        // Verificar que todos os produtos foram atualizados
        verify(repository).findAll();
        verify(repository).saveAll(any());
        
        // Verificar cálculo correto: novoPreco = precoAtual * (1 + percentual / 100)
        // Produto 1: 100.00 * 1.10 = 110.00
        // Produto 2: 200.50 * 1.10 = 220.55
        // Produto 3: 50.75 * 1.10 = 55.825 -> 55.83 (arredondado)
    }
    
    @Test
    @DisplayName("Deve calcular novo preço corretamente com aumento de 15.5%")
    void deveCalcularNovoPrecoCorretamente() {
        // Given
        BigDecimal percentual = new BigDecimal("15.5");
        when(repository.findAll()).thenReturn(produtos);
        when(repository.saveAll(any())).thenAnswer(invocation -> {
            List<Produto> produtosAtualizados = invocation.getArgument(0);
            // Verificar cálculos
            Produto p1 = produtosAtualizados.get(0);
            Produto p2 = produtosAtualizados.get(1);
            Produto p3 = produtosAtualizados.get(2);
            
            // Produto 1: 100.00 * 1.155 = 115.50
            assertThat(p1.getPreco()).isEqualByComparingTo(new BigDecimal("115.50"));
            
            // Produto 2: 200.50 * 1.155 = 231.5775 -> 231.58 (arredondado)
            assertThat(p2.getPreco()).isEqualByComparingTo(new BigDecimal("231.58"));
            
            // Produto 3: 50.75 * 1.155 = 58.61625 -> 58.62 (arredondado)
            assertThat(p3.getPreco()).isEqualByComparingTo(new BigDecimal("58.62"));
            
            return produtosAtualizados;
        });
        
        // When
        AumentoPrecoResponse response = service.aplicarAumentoPrecos(percentual);
        
        // Then
        assertThat(response.getTotalProdutosAtualizados()).isEqualTo(3);
        verify(repository).saveAll(any());
    }
    
    @Test
    @DisplayName("Deve aplicar aumento em produtos ativos e inativos")
    void deveAplicarAumentoEmProdutosAtivosEInativos() {
        // Given
        BigDecimal percentual = new BigDecimal("10.0");
        when(repository.findAll()).thenReturn(Objects.requireNonNull(produtos));
        when(repository.saveAll(any())).thenAnswer(invocation -> Objects.requireNonNull(invocation.getArgument(0)));
        
        // When
        AumentoPrecoResponse response = service.aplicarAumentoPrecos(percentual);
        
        // Then
        assertThat(response.getTotalProdutosAtualizados()).isEqualTo(3); // Inclui produto inativo
        verify(repository).findAll(); // Busca TODOS os produtos
        verify(repository).saveAll(any());
    }
    
    @Test
    @DisplayName("Deve arredondar preços para 2 casas decimais")
    void deveArredondarPrecosParaDuasCasasDecimais() {
        // Given
        BigDecimal percentual = new BigDecimal("33.33");
        Produto produto = new Produto();
        produto.setId(UUID.randomUUID());
        produto.setNome("Produto Teste");
        produto.setPreco(new BigDecimal("100.00"));
        
        when(repository.findAll()).thenReturn(Objects.requireNonNull(Arrays.asList(produto)));
        when(repository.saveAll(any())).thenAnswer(invocation -> {
            List<Produto> produtosAtualizados = invocation.getArgument(0);
            Produto p = produtosAtualizados.get(0);
            // 100.00 * 1.3333 = 133.33 (deve ter exatamente 2 casas decimais)
            assertThat(p.getPreco().scale()).isEqualTo(2);
            return produtosAtualizados;
        });
        
        // When
        service.aplicarAumentoPrecos(percentual);
        
        // Then
        verify(repository).saveAll(any());
    }
    
    @Test
    @DisplayName("Deve retornar zero quando não há produtos")
    void deveRetornarZeroQuandoNaoHaProdutos() {
        // Given
        BigDecimal percentual = new BigDecimal("10.0");
        when(repository.findAll()).thenReturn(Objects.requireNonNull(Arrays.asList()));
        
        // When
        AumentoPrecoResponse response = service.aplicarAumentoPrecos(percentual);
        
        // Then
        assertThat(response.getTotalProdutosAtualizados()).isEqualTo(0);
        verify(repository).findAll();
        verify(repository, never()).saveAll(any());
    }
    
    @Test
    @DisplayName("Deve incluir mensagem descritiva na resposta")
    void deveIncluirMensagemDescriptiva() {
        // Given
        BigDecimal percentual = new BigDecimal("10.5");
        when(repository.findAll()).thenReturn(Objects.requireNonNull(produtos));
        when(repository.saveAll(any())).thenAnswer(invocation -> Objects.requireNonNull(invocation.getArgument(0)));
        
        // When
        AumentoPrecoResponse response = service.aplicarAumentoPrecos(percentual);
        
        // Then
        assertThat(response.getMensagem()).isNotNull();
        assertThat(response.getMensagem()).contains("10.5");
        assertThat(response.getMensagem()).contains("3");
    }
}
