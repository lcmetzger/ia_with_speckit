package com.example.produtos.integration;

import com.example.produtos.application.dto.ProdutoPatchRequest;
import com.example.produtos.application.dto.ProdutoRequest;
import com.example.produtos.domain.produto.model.Produto;
import com.example.produtos.domain.produto.repository.ProdutoRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testes de integração para ProdutoController.
 * 
 * Testa o fluxo completo HTTP -> Controller -> Service -> Repository.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@DisplayName("ProdutoController Integration Tests")
class ProdutoControllerIntegrationTest {
    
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
    @DisplayName("Deve criar produto via POST /api/produtos")
    void deveCriarProdutoViaPost() throws Exception {
        // Given
        ProdutoRequest request = new ProdutoRequest();
        request.setNome("Notebook Dell");
        request.setDescricao("Notebook Dell Inspiron 15");
        request.setPreco(new BigDecimal("3499.99"));
        request.setQuantidadeEstoque(10);
        
        // When & Then
        mockMvc.perform(post("/api/produtos")
                .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON))
                .content(Objects.requireNonNull(objectMapper.writeValueAsString(request))))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.nome").value("Notebook Dell"))
            .andExpect(jsonPath("$.preco").value(3499.99))
            .andExpect(jsonPath("$.ativo").value(true))
            .andExpect(jsonPath("$._links.self").exists())
            .andExpect(jsonPath("$._links.update").exists())
            .andExpect(jsonPath("$._links.delete").exists());
    }
    
    @Test
    @DisplayName("Deve retornar erro 400 quando dados inválidos")
    void deveRetornarErro400QuandoDadosInvalidos() throws Exception {
        // Given
        ProdutoRequest request = new ProdutoRequest();
        request.setNome("AB"); // Muito curto (min 3)
        request.setPreco(new BigDecimal("-10")); // Negativo
        
        // When & Then
        mockMvc.perform(post("/api/produtos")
                .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON))
                .content(Objects.requireNonNull(objectMapper.writeValueAsString(request))))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.validationErrors").isArray());
    }
    
    @Test
    @DisplayName("Deve retornar erro 409 quando produto duplicado")
    void deveRetornarErro409QuandoProdutoDuplicado() throws Exception {
        // Given - Criar produto existente
        Produto existente = new Produto();
        existente.setNome("Produto Existente");
        existente.setPreco(new BigDecimal("100.00"));
        existente.setQuantidadeEstoque(5);
        repository.save(existente);
        
        ProdutoRequest request = new ProdutoRequest();
        request.setNome("Produto Existente"); // Mesmo nome
        request.setPreco(new BigDecimal("200.00"));
        request.setQuantidadeEstoque(10);
        
        // When & Then
        mockMvc.perform(post("/api/produtos")
                .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON))
                .content(Objects.requireNonNull(objectMapper.writeValueAsString(request))))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.status").value(409))
            .andExpect(jsonPath("$.detail").value(Objects.requireNonNull(containsString("já existe"))));
    }
    
    @Test
    @DisplayName("Deve listar produtos via GET /api/produtos")
    void deveListarProdutosViaGet() throws Exception {
        // Given - Criar alguns produtos
        Produto produto1 = new Produto();
        produto1.setNome("Produto 1");
        produto1.setPreco(new BigDecimal("100.00"));
        produto1.setQuantidadeEstoque(10);
        repository.save(produto1);
        
        Produto produto2 = new Produto();
        produto2.setNome("Produto 2");
        produto2.setPreco(new BigDecimal("200.00"));
        produto2.setQuantidadeEstoque(20);
        repository.save(produto2);
        
        // When & Then
        mockMvc.perform(get("/api/produtos")
                .param("page", "0")
                .param("size", "20"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$._embedded").exists())
            .andExpect(jsonPath("$._links.self").exists())
            .andExpect(jsonPath("$.page.size").value(20))
            .andExpect(jsonPath("$.page.totalElements").value(2))
            .andExpect(jsonPath("$.page.number").value(0));
    }
    
    @Test
    @DisplayName("Deve buscar produto por ID via GET /api/produtos/{id}")
    void deveBuscarProdutoPorIdViaGet() throws Exception {
        // Given - Criar produto
        Produto produto = new Produto();
        produto.setNome("Produto Teste");
        produto.setPreco(new BigDecimal("150.00"));
        produto.setQuantidadeEstoque(15);
        Produto salvo = repository.save(produto);
        
        // When & Then
        mockMvc.perform(get("/api/produtos/{id}", Objects.requireNonNull(salvo.getId())))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(Objects.requireNonNull(salvo.getId()).toString()))
            .andExpect(jsonPath("$.nome").value("Produto Teste"))
            .andExpect(jsonPath("$.preco").value(150.00))
            .andExpect(jsonPath("$._links.self").exists())
            .andExpect(jsonPath("$._links.update").exists())
            .andExpect(jsonPath("$._links.delete").exists());
    }
    
    @Test
    @DisplayName("Deve retornar erro 404 quando produto não encontrado")
    void deveRetornarErro404QuandoProdutoNaoEncontrado() throws Exception {
        // Given
        UUID idInexistente = UUID.randomUUID();
        
        // When & Then
        mockMvc.perform(get("/api/produtos/{id}", idInexistente))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.detail").value(Objects.requireNonNull(containsString("não encontrado"))));
    }
    
    @Test
    @DisplayName("Deve filtrar produtos por status ativo")
    void deveFiltrarProdutosPorStatusAtivo() throws Exception {
        // Given - Criar produtos ativos e inativos
        Produto ativo = new Produto();
        ativo.setNome("Produto Ativo");
        ativo.setPreco(new BigDecimal("100.00"));
        ativo.setQuantidadeEstoque(10);
        ativo.setAtivo(true);
        repository.save(ativo);
        
        Produto inativo = new Produto();
        inativo.setNome("Produto Inativo");
        inativo.setPreco(new BigDecimal("200.00"));
        inativo.setQuantidadeEstoque(20);
        inativo.setAtivo(false);
        repository.save(inativo);
        
        // When & Then - Listar apenas ativos (default)
        mockMvc.perform(get("/api/produtos"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$._embedded").exists())
            .andExpect(jsonPath("$.page.totalElements").value(1));
        
        // When & Then - Listar apenas inativos
        mockMvc.perform(get("/api/produtos")
                .param("ativo", "false"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$._embedded").exists())
            .andExpect(jsonPath("$.page.totalElements").value(1));
    }
    
    @Test
    @DisplayName("Deve retornar lista vazia quando não há produtos")
    void deveRetornarListaVaziaQuandoNaoHaProdutos() throws Exception {
        // Given - Nenhum produto no banco
        
        // When & Then
        mockMvc.perform(get("/api/produtos"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.page.totalElements").value(0));
    }
    
    @Test
    @DisplayName("Deve limitar tamanho de página ao máximo configurado")
    void deveLimitarTamanhoPaginaAoMaximoConfigurado() throws Exception {
        // When & Then
        // Nota: O Spring Data limita automaticamente o tamanho máximo configurado em WebConfig
        // Mesmo que seja solicitado 21, o Spring limita para 20
        mockMvc.perform(get("/api/produtos")
                .param("page", "0")
                .param("size", "21")) // Excede máximo de 20, mas será limitado
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.page.size").value(20)); // Deve ser limitado a 20
    }
    
    @Test
    @DisplayName("Deve atualizar produto completo via PUT /api/produtos/{id}")
    void deveAtualizarProdutoCompletoViaPut() throws Exception {
        // Given - Criar produto
        Produto produto = new Produto();
        produto.setNome("Produto Original");
        produto.setPreco(new BigDecimal("100.00"));
        produto.setQuantidadeEstoque(10);
        Produto salvo = repository.save(produto);
        
        ProdutoRequest request = new ProdutoRequest();
        request.setNome("Produto Atualizado");
        request.setPreco(new BigDecimal("150.00"));
        request.setQuantidadeEstoque(20);
        
        // When & Then
        mockMvc.perform(put("/api/produtos/{id}", Objects.requireNonNull(salvo.getId()))
                .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON))
                .content(Objects.requireNonNull(objectMapper.writeValueAsString(request))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nome").value("Produto Atualizado"))
            .andExpect(jsonPath("$.preco").value(150.00))
            .andExpect(jsonPath("$.quantidadeEstoque").value(20))
            .andExpect(jsonPath("$._links.self").exists());
    }
    
    @Test
    @DisplayName("Deve atualizar produto parcialmente via PATCH /api/produtos/{id}")
    void deveAtualizarProdutoParcialmenteViaPatch() throws Exception {
        // Given - Criar produto
        Produto produto = new Produto();
        produto.setNome("Produto Original");
        produto.setPreco(new BigDecimal("100.00"));
        produto.setQuantidadeEstoque(10);
        Produto salvo = repository.save(produto);
        
        ProdutoPatchRequest patchRequest = new ProdutoPatchRequest();
        patchRequest.setQuantidadeEstoque(50); // Apenas atualizar estoque
        
        // When & Then
        mockMvc.perform(patch("/api/produtos/{id}", Objects.requireNonNull(salvo.getId()))
                .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON))
                .content(Objects.requireNonNull(objectMapper.writeValueAsString(patchRequest))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nome").value("Produto Original")) // Não mudou
            .andExpect(jsonPath("$.preco").value(100.00)) // Não mudou
            .andExpect(jsonPath("$.quantidadeEstoque").value(50)) // Atualizado
            .andExpect(jsonPath("$._links.self").exists());
    }
    
    @Test
    @DisplayName("Deve retornar erro 409 ao atualizar com nome duplicado")
    void deveRetornarErro409AoAtualizarComNomeDuplicado() throws Exception {
        // Given - Criar dois produtos
        Produto produto1 = new Produto();
        produto1.setNome("Produto A");
        produto1.setPreco(new BigDecimal("100.00"));
        produto1.setQuantidadeEstoque(10);
        repository.save(produto1);
        
        Produto produto2 = new Produto();
        produto2.setNome("Produto B");
        produto2.setPreco(new BigDecimal("200.00"));
        produto2.setQuantidadeEstoque(20);
        Produto salvo2 = repository.save(produto2);
        
        ProdutoRequest request = new ProdutoRequest();
        request.setNome("Produto A"); // Tentar usar nome do produto1
        request.setPreco(new BigDecimal("300.00"));
        request.setQuantidadeEstoque(30);
        
        // When & Then
        mockMvc.perform(put("/api/produtos/{id}", Objects.requireNonNull(salvo2.getId()))
                .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON))
                .content(Objects.requireNonNull(objectMapper.writeValueAsString(request))))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.status").value(409))
            .andExpect(jsonPath("$.detail").value(Objects.requireNonNull(containsString("já existe"))));
    }
    
    @Test
    @DisplayName("Deve reativar produto inativo via PATCH")
    void deveReativarProdutoInativoViaPatch() throws Exception {
        // Given - Criar produto inativo
        Produto produto = new Produto();
        produto.setNome("Produto Inativo");
        produto.setPreco(new BigDecimal("100.00"));
        produto.setQuantidadeEstoque(10);
        produto.setAtivo(false);
        Produto salvo = repository.save(produto);
        
        ProdutoPatchRequest patchRequest = new ProdutoPatchRequest();
        patchRequest.setAtivo(true);
        
        // When & Then
        mockMvc.perform(patch("/api/produtos/{id}", Objects.requireNonNull(salvo.getId()))
                .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON))
                .content(Objects.requireNonNull(objectMapper.writeValueAsString(patchRequest))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.ativo").value(true));
    }
    
    @Test
    @DisplayName("Deve desativar produto via DELETE /api/produtos/{id}")
    void deveDesativarProdutoViaDelete() throws Exception {
        // Given - Criar produto ativo
        Produto produto = new Produto();
        produto.setNome("Produto Para Desativar");
        produto.setPreco(new BigDecimal("100.00"));
        produto.setQuantidadeEstoque(10);
        produto.setAtivo(true);
        Produto salvo = repository.save(produto);
        
        // When & Then
        mockMvc.perform(delete("/api/produtos/{id}", Objects.requireNonNull(salvo.getId())))
            .andExpect(status().isNoContent());
        
        // Verificar que produto foi desativado
        Produto produtoDesativado = repository.findById(Objects.requireNonNull(salvo.getId())).orElseThrow();
        assertThat(produtoDesativado.getAtivo()).isFalse();
    }
    
    @Test
    @DisplayName("Deve retornar erro 404 ao desativar produto inexistente")
    void deveRetornarErro404AoDesativarProdutoInexistente() throws Exception {
        // Given
        UUID idInexistente = UUID.randomUUID();
        
        // When & Then
        mockMvc.perform(delete("/api/produtos/{id}", idInexistente))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.detail").value(Objects.requireNonNull(containsString("não encontrado"))));
    }
    
    @Test
    @DisplayName("Deve verificar que produto desativado não aparece em listagem padrão")
    void deveVerificarProdutoDesativadoNaoApareceEmListagemPadrao() throws Exception {
        // Given - Criar produtos ativos e inativos
        Produto ativo = new Produto();
        ativo.setNome("Produto Ativo");
        ativo.setPreco(new BigDecimal("100.00"));
        ativo.setQuantidadeEstoque(10);
        ativo.setAtivo(true);
        repository.save(ativo);
        
        Produto inativo = new Produto();
        inativo.setNome("Produto Inativo");
        inativo.setPreco(new BigDecimal("200.00"));
        inativo.setQuantidadeEstoque(20);
        inativo.setAtivo(false);
        repository.save(inativo);
        
        // When & Then - Listagem padrão deve retornar apenas ativos
        mockMvc.perform(get("/api/produtos"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.page.totalElements").value(1))
            .andExpect(jsonPath("$._embedded").exists());
    }
}
