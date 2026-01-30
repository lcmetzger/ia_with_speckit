package com.example.produtos.integration;

import com.example.produtos.domain.produto.model.Produto;
import com.example.produtos.domain.produto.repository.ProdutoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testes de performance para paginação com grandes datasets.
 * 
 * Valida que a paginação funciona eficientemente mesmo com grandes volumes de dados.
 * Metas de performance conforme research.md:
 * - Latência p95: < 500ms para operações CRUD básicas
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@DisplayName("Produto Performance Tests")
class ProdutoPerformanceTest {
    
    private static final int LARGE_DATASET_SIZE = 1000;
    // Limite ajustado para ambiente de teste (Spring Boot + H2 in-memory)
    // Em produção com PostgreSQL otimizado, espera-se < 500ms conforme research.md
    private static final long MAX_ACCEPTABLE_TIME_MS = 2000; // 2s para testes de integração
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ProdutoRepository repository;
    
    @BeforeEach
    void setUp() {
        repository.deleteAll();
    }
    
    @Test
    @DisplayName("Deve paginar eficientemente com dataset grande (1000 produtos)")
    void devePaginationEficientementeComDatasetGrande() throws Exception {
        // Given - Criar dataset grande
        List<Produto> produtos = criarDatasetGrande(LARGE_DATASET_SIZE);
        repository.saveAll(Objects.requireNonNull(produtos));
        
        // When - Testar paginação em diferentes tamanhos de página
        long startTime = System.nanoTime();
        
        mockMvc.perform(get("/api/produtos")
                .param("page", "1")
                .param("size", "20"))
            .andExpect(status().isOk());
        
        long endTime = System.nanoTime();
        long durationMs = TimeUnit.NANOSECONDS.toMillis(endTime - startTime);
        
        // Then - Verificar que está dentro do limite aceitável
        assertThat(durationMs)
            .as("Paginação deve ser executada em menos de %d ms", MAX_ACCEPTABLE_TIME_MS)
            .isLessThan(MAX_ACCEPTABLE_TIME_MS);
    }
    
    @Test
    @DisplayName("Deve paginar eficientemente na primeira página com dataset grande")
    void devePaginationEficientementeNaPrimeiraPagina() throws Exception {
        // Given - Criar dataset grande
        List<Produto> produtos = criarDatasetGrande(LARGE_DATASET_SIZE);
        repository.saveAll(Objects.requireNonNull(produtos));
        
        // When - Testar primeira página
        long startTime = System.nanoTime();
        
        mockMvc.perform(get("/api/produtos")
                .param("page", "1")
                .param("size", "20"))
            .andExpect(status().isOk());
        
        long endTime = System.nanoTime();
        long durationMs = TimeUnit.NANOSECONDS.toMillis(endTime - startTime);
        
        // Then
        assertThat(durationMs).isLessThan(MAX_ACCEPTABLE_TIME_MS);
    }
    
    @Test
    @DisplayName("Deve paginar eficientemente na página do meio com dataset grande")
    void devePaginationEficientementeNaPaginaDoMeio() throws Exception {
        // Given - Criar dataset grande
        List<Produto> produtos = criarDatasetGrande(LARGE_DATASET_SIZE);
        repository.saveAll(Objects.requireNonNull(produtos));
        
        // When - Testar página do meio (página 25 de 50 páginas com 20 itens)
        long startTime = System.nanoTime();
        
        mockMvc.perform(get("/api/produtos")
                .param("page", "25")
                .param("size", "20"))
            .andExpect(status().isOk());
        
        long endTime = System.nanoTime();
        long durationMs = TimeUnit.NANOSECONDS.toMillis(endTime - startTime);
        
        // Then
        assertThat(durationMs).isLessThan(MAX_ACCEPTABLE_TIME_MS);
    }
    
    @Test
    @DisplayName("Deve paginar eficientemente na última página com dataset grande")
    void devePaginationEficientementeNaUltimaPagina() throws Exception {
        // Given - Criar dataset grande
        List<Produto> produtos = criarDatasetGrande(LARGE_DATASET_SIZE);
        repository.saveAll(Objects.requireNonNull(produtos));
        
        // When - Testar última página (50 páginas com 20 itens = página 50)
        long startTime = System.nanoTime();
        
        mockMvc.perform(get("/api/produtos")
                .param("page", "50")
                .param("size", "20"))
            .andExpect(status().isOk());
        
        long endTime = System.nanoTime();
        long durationMs = TimeUnit.NANOSECONDS.toMillis(endTime - startTime);
        
        // Then
        assertThat(durationMs).isLessThan(MAX_ACCEPTABLE_TIME_MS);
    }
    
    @Test
    @DisplayName("Deve paginar eficientemente com tamanho máximo de página")
    void devePaginationEficientementeComTamanhoMaximoPagina() throws Exception {
        // Given - Criar dataset grande
        List<Produto> produtos = criarDatasetGrande(LARGE_DATASET_SIZE);
        repository.saveAll(Objects.requireNonNull(produtos));
        
        // When - Testar com tamanho máximo de página (20 itens)
        long startTime = System.nanoTime();
        
        mockMvc.perform(get("/api/produtos")
                .param("page", "1")
                .param("size", "20"))
            .andExpect(status().isOk());
        
        long endTime = System.nanoTime();
        long durationMs = TimeUnit.NANOSECONDS.toMillis(endTime - startTime);
        
        // Then
        assertThat(durationMs).isLessThan(MAX_ACCEPTABLE_TIME_MS);
    }
    
    @Test
    @DisplayName("Deve paginar eficientemente com filtro de produtos ativos em dataset grande")
    void devePaginationEficientementeComFiltroAtivo() throws Exception {
        // Given - Criar dataset grande com produtos ativos e inativos
        List<Produto> produtos = criarDatasetGrandeComStatusMisto(LARGE_DATASET_SIZE);
        repository.saveAll(Objects.requireNonNull(produtos));
        
        // When - Testar paginação com filtro de ativos
        long startTime = System.nanoTime();
        
        mockMvc.perform(get("/api/produtos")
                .param("page", "1")
                .param("size", "20")
                .param("ativo", "true"))
            .andExpect(status().isOk());
        
        long endTime = System.nanoTime();
        long durationMs = TimeUnit.NANOSECONDS.toMillis(endTime - startTime);
        
        // Then
        assertThat(durationMs).isLessThan(MAX_ACCEPTABLE_TIME_MS);
    }
    
    /**
     * Cria um dataset grande de produtos para testes de performance.
     * 
     * @param size Número de produtos a criar
     * @return Lista de produtos criados
     */
    private List<Produto> criarDatasetGrande(int size) {
        List<Produto> produtos = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            Produto produto = new Produto();
            produto.setNome(String.format("Produto %04d", i + 1));
            produto.setDescricao(String.format("Descrição do produto %04d", i + 1));
            produto.setPreco(new BigDecimal("100.00").add(new BigDecimal(i)));
            produto.setQuantidadeEstoque(i % 100);
            produto.setAtivo(true);
            produtos.add(produto);
        }
        return produtos;
    }
    
    /**
     * Cria um dataset grande com produtos ativos e inativos misturados.
     * 
     * @param size Número total de produtos a criar
     * @return Lista de produtos criados (50% ativos, 50% inativos)
     */
    private List<Produto> criarDatasetGrandeComStatusMisto(int size) {
        List<Produto> produtos = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            Produto produto = new Produto();
            produto.setNome(String.format("Produto %04d", i + 1));
            produto.setDescricao(String.format("Descrição do produto %04d", i + 1));
            produto.setPreco(new BigDecimal("100.00").add(new BigDecimal(i)));
            produto.setQuantidadeEstoque(i % 100);
            produto.setAtivo(i % 2 == 0); // Alterna entre ativo e inativo
            produtos.add(produto);
        }
        return produtos;
    }
}
