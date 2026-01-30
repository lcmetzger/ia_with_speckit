package com.example.produtos.integration;

import java.math.BigDecimal;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.transaction.annotation.Transactional;

import com.example.produtos.application.dto.AumentoPrecoRequest;
import com.example.produtos.domain.produto.model.Produto;
import com.example.produtos.domain.produto.repository.ProdutoRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Testes de integração para endpoint de aumento de preços em massa.
 * 
 * Testa o fluxo completo HTTP -> Controller -> Service -> Repository.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@DisplayName("Produto Aumento Preço Integration Tests")
class ProdutoAumentoPrecoIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Autowired
    private ProdutoRepository repository;
    
    @BeforeEach
    void setUp() {
        repository.deleteAll();
    }
    
    @Test
    @DisplayName("Deve aplicar aumento de 10% em todos os produtos via POST /api/produtos/aumento-precos")
    void deveAplicarAumentoDe10Porcento() throws Exception {
        // Given - Criar produtos
        Produto produto1 = criarProduto("Produto 1", new BigDecimal("100.00"), true);
        Produto produto2 = criarProduto("Produto 2", new BigDecimal("200.50"), true);
        Produto produto3 = criarProduto("Produto 3", new BigDecimal("50.75"), false); // Inativo
        
        AumentoPrecoRequest request = new AumentoPrecoRequest();
        request.setPercentual(new BigDecimal("10.0"));
        
        // When & Then
        mockMvc.perform(post("/api/produtos/aumento-precos")
                .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON))
                .content(Objects.requireNonNull(objectMapper.writeValueAsString(request))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalProdutosAtualizados").value(3))
            .andExpect(jsonPath("$.percentualAplicado").value(10.0))
            .andExpect(jsonPath("$.mensagem").value(Objects.requireNonNull(containsString("10.0"))))
            .andExpect(jsonPath("$.mensagem").value(Objects.requireNonNull(containsString("3"))))
            .andExpect(jsonPath("$._links.self").exists())
            .andExpect(jsonPath("$._links.produtos").exists());
        
        // Verificar que preços foram atualizados corretamente
        Produto p1Atualizado = repository.findById(Objects.requireNonNull(produto1.getId())).orElseThrow();
        Produto p2Atualizado = repository.findById(Objects.requireNonNull(produto2.getId())).orElseThrow();
        Produto p3Atualizado = repository.findById(Objects.requireNonNull(produto3.getId())).orElseThrow();
        
        // Produto 1: 100.00 * 1.10 = 110.00
        assertThat(p1Atualizado.getPreco()).isEqualByComparingTo(new BigDecimal("110.00"));
        
        // Produto 2: 200.50 * 1.10 = 220.55
        assertThat(p2Atualizado.getPreco()).isEqualByComparingTo(new BigDecimal("220.55"));
        
        // Produto 3: 50.75 * 1.10 = 55.825 -> 55.83 (arredondado)
        assertThat(p3Atualizado.getPreco()).isEqualByComparingTo(new BigDecimal("55.83"));
    }
    
    @Test
    @DisplayName("Deve aplicar aumento em produtos ativos e inativos")
    void deveAplicarAumentoEmProdutosAtivosEInativos() throws Exception {
        // Given - Criar produtos ativos e inativos
        Produto ativo = criarProduto("Produto Ativo", new BigDecimal("100.00"), true);
        Produto inativo = criarProduto("Produto Inativo", new BigDecimal("200.00"), false);
        
        AumentoPrecoRequest request = new AumentoPrecoRequest();
        request.setPercentual(new BigDecimal("15.0"));
        
        // When & Then
        mockMvc.perform(post("/api/produtos/aumento-precos")
                .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON))
                .content(Objects.requireNonNull(objectMapper.writeValueAsString(request))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalProdutosAtualizados").value(2)); // Ambos atualizados
        
        // Verificar ambos foram atualizados
        Produto ativoAtualizado = repository.findById(Objects.requireNonNull(ativo.getId())).orElseThrow();
        Produto inativoAtualizado = repository.findById(Objects.requireNonNull(inativo.getId())).orElseThrow();
        
        assertThat(ativoAtualizado.getPreco()).isEqualByComparingTo(new BigDecimal("115.00"));
        assertThat(inativoAtualizado.getPreco()).isEqualByComparingTo(new BigDecimal("230.00"));
    }
    
    @Test
    @DisplayName("Deve retornar erro 400 quando percentual é zero")
    void deveRetornarErro400QuandoPercentualZero() throws Exception {
        // Given
        AumentoPrecoRequest request = new AumentoPrecoRequest();
        request.setPercentual(BigDecimal.ZERO);
        
        // When & Then
        mockMvc.perform(post("/api/produtos/aumento-precos")
                .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON))
                .content(Objects.requireNonNull(objectMapper.writeValueAsString(request))))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.detail").value(Objects.requireNonNull(containsString("maior que zero"))));
    }
    
    @Test
    @DisplayName("Deve retornar erro 400 quando percentual é negativo")
    void deveRetornarErro400QuandoPercentualNegativo() throws Exception {
        // Given
        AumentoPrecoRequest request = new AumentoPrecoRequest();
        request.setPercentual(new BigDecimal("-5.0"));
        
        // When & Then
        mockMvc.perform(post("/api/produtos/aumento-precos")
                .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON))
                .content(Objects.requireNonNull(objectMapper.writeValueAsString(request))))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.detail").value(Objects.requireNonNull(containsString("maior que zero"))));
    }
    
    @Test
    @DisplayName("Deve retornar erro 400 quando percentual é nulo")
    void deveRetornarErro400QuandoPercentualNulo() throws Exception {
        // Given
        AumentoPrecoRequest request = new AumentoPrecoRequest();
        request.setPercentual(null);
        
        // When & Then
        mockMvc.perform(post("/api/produtos/aumento-precos")
                .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON))
                .content(Objects.requireNonNull(objectMapper.writeValueAsString(request))))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.detail").value(Objects.requireNonNull(containsString("obrigatório"))));
    }
    
    @Test
    @DisplayName("Deve calcular corretamente aumento de 15.5%")
    void deveCalcularCorretamenteAumentoDe15_5Porcento() throws Exception {
        // Given
        Produto produto = criarProduto("Produto Teste", new BigDecimal("100.00"), true);
        
        AumentoPrecoRequest request = new AumentoPrecoRequest();
        request.setPercentual(new BigDecimal("15.5"));
        
        // When
        mockMvc.perform(post("/api/produtos/aumento-precos")
                .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON))
                .content(Objects.requireNonNull(objectMapper.writeValueAsString(request))))
            .andExpect(status().isOk());
        
        // Then - Verificar cálculo: 100.00 * 1.155 = 115.50
        Produto produtoAtualizado = repository.findById(Objects.requireNonNull(produto.getId())).orElseThrow();
        assertThat(produtoAtualizado.getPreco()).isEqualByComparingTo(new BigDecimal("115.50"));
    }
    
    @Test
    @DisplayName("Deve retornar zero quando não há produtos")
    void deveRetornarZeroQuandoNaoHaProdutos() throws Exception {
        // Given - Nenhum produto no banco
        AumentoPrecoRequest request = new AumentoPrecoRequest();
        request.setPercentual(new BigDecimal("10.0"));
        
        // When & Then
        mockMvc.perform(post("/api/produtos/aumento-precos")
                .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON))
                .content(Objects.requireNonNull(objectMapper.writeValueAsString(request))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalProdutosAtualizados").value(0))
            .andExpect(jsonPath("$.percentualAplicado").value(10.0));
    }
    
    @Test
    @DisplayName("Deve incluir links HATEOAS na resposta")
    void deveIncluirLinksHateoasNaResposta() throws Exception {
        // Given
        criarProduto("Produto Teste", new BigDecimal("100.00"), true);
        
        AumentoPrecoRequest request = new AumentoPrecoRequest();
        request.setPercentual(new BigDecimal("10.0"));
        
        // When & Then
        mockMvc.perform(post("/api/produtos/aumento-precos")
                .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON))
                .content(Objects.requireNonNull(objectMapper.writeValueAsString(request))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$._links.self.href").exists())
            .andExpect(jsonPath("$._links.produtos.href").exists());
    }
    
    @Test
    @DisplayName("Deve arredondar preços para 2 casas decimais")
    void deveArredondarPrecosParaDuasCasasDecimais() throws Exception {
        // Given - Preço que resultará em mais de 2 casas decimais
        Produto produto = criarProduto("Produto Teste", new BigDecimal("100.00"), true);
        
        AumentoPrecoRequest request = new AumentoPrecoRequest();
        request.setPercentual(new BigDecimal("33.33"));
        
        // When
        mockMvc.perform(post("/api/produtos/aumento-precos")
                .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON))
                .content(Objects.requireNonNull(objectMapper.writeValueAsString(request))))
            .andExpect(status().isOk());
        
        // Then - Verificar que preço tem exatamente 2 casas decimais
        Produto produtoAtualizado = repository.findById(Objects.requireNonNull(produto.getId())).orElseThrow();
        assertThat(produtoAtualizado.getPreco().scale()).isEqualTo(2);
        // 100.00 * 1.3333 = 133.33
        assertThat(produtoAtualizado.getPreco()).isEqualByComparingTo(new BigDecimal("133.33"));
    }
    
    @Test
    @DisplayName("Deve ser operação transacional (rollback em caso de erro)")
    void deveSerOperacaoTransacional() throws Exception {
        // Given - Criar produtos
        Produto produto1 = criarProduto("Produto 1", new BigDecimal("100.00"), true);
        Produto produto2 = criarProduto("Produto 2", new BigDecimal("200.00"), true);
        
        BigDecimal precoOriginal1 = produto1.getPreco();
        BigDecimal precoOriginal2 = produto2.getPreco();
        
        // Simular erro: percentual inválido
        AumentoPrecoRequest request = new AumentoPrecoRequest();
        request.setPercentual(BigDecimal.ZERO);
        
        // When - Tentar aplicar aumento inválido
        mockMvc.perform(post("/api/produtos/aumento-precos")
                .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON))
                .content(Objects.requireNonNull(objectMapper.writeValueAsString(request))))
            .andExpect(status().isBadRequest());
        
        // Then - Verificar que nenhum produto foi atualizado (rollback)
        Produto p1Verificado = repository.findById(Objects.requireNonNull(produto1.getId())).orElseThrow();
        Produto p2Verificado = repository.findById(Objects.requireNonNull(produto2.getId())).orElseThrow();
        
        assertThat(p1Verificado.getPreco()).isEqualByComparingTo(precoOriginal1);
        assertThat(p2Verificado.getPreco()).isEqualByComparingTo(precoOriginal2);
    }
    
    // Helper method
    private Produto criarProduto(String nome, BigDecimal preco, boolean ativo) {
        Produto produto = new Produto();
        produto.setNome(nome);
        produto.setPreco(preco);
        produto.setQuantidadeEstoque(10);
        produto.setAtivo(ativo);
        return repository.save(produto);
    }
}
