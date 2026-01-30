package com.example.produtos.application.service;

import com.example.produtos.application.dto.ProdutoRequest;
import com.example.produtos.application.dto.ProdutoResponse;
import com.example.produtos.domain.produto.model.Produto;
import com.example.produtos.domain.produto.repository.ProdutoRepository;
import com.example.produtos.application.dto.ProdutoPatchRequest;
import com.example.produtos.shared.exception.ProdutoDuplicadoException;
import com.example.produtos.shared.exception.ProdutoNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Testes unitários para ProdutoApplicationService.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ProdutoApplicationService Tests")
@SuppressWarnings("null")
class ProdutoApplicationServiceTest {
    
    @Mock
    private ProdutoRepository repository;
    
    @InjectMocks
    private ProdutoApplicationService service;
    
    private ProdutoRequest request;
    
    // Método usado pelo JUnit via reflexão (@BeforeEach)
    // Este aviso do linter é um falso positivo conhecido
    @BeforeEach
    void setUp() {
        request = new ProdutoRequest();
        request.setNome("Notebook Dell");
        request.setDescricao("Notebook Dell Inspiron 15");
        request.setPreco(new BigDecimal("3499.99"));
        request.setQuantidadeEstoque(10);
    }
    
    @Test
    @DisplayName("Deve criar produto com sucesso")
    @SuppressWarnings("null")
    void deveCriarProdutoComSucesso() {
        // Given
        UUID produtoId = UUID.randomUUID();
        Produto produtoSalvo = new Produto();
        produtoSalvo.setId(produtoId);
        produtoSalvo.setNome(request.getNome());
        produtoSalvo.setPreco(request.getPreco());
        produtoSalvo.setQuantidadeEstoque(request.getQuantidadeEstoque());
        produtoSalvo.setAtivo(true);
        
        when(repository.existsByNome(request.getNome())).thenReturn(false);
        Produto produtoSalvoNonNull = Objects.requireNonNull(produtoSalvo);
        when(repository.save(any(Produto.class))).thenReturn(produtoSalvoNonNull);
        
        // When
        ProdutoResponse response = service.criar(request);
        
        // Then
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(produtoId);
        assertThat(response.getNome()).isEqualTo(request.getNome());
        assertThat(response.getPreco()).isEqualByComparingTo(request.getPreco());
        assertThat(response.getAtivo()).isTrue();
        
        verify(repository).existsByNome(request.getNome());
        verify(repository).save(any(Produto.class));
    }
    
    @Test
    @DisplayName("Deve lançar exceção quando produto com mesmo nome já existe")
    void deveLancarExcecaoQuandoProdutoDuplicado() {
        // Given
        when(repository.existsByNome(request.getNome())).thenReturn(true);
        
        // When & Then
        assertThatThrownBy(() -> service.criar(request))
            .isInstanceOf(ProdutoDuplicadoException.class)
            .hasMessageContaining("já existe");
        
        verify(repository).existsByNome(request.getNome());
        verify(repository, never()).save(any(Produto.class));
    }
    
    @Test
    @DisplayName("Deve listar produtos com paginação")
    void deveListarProdutosComPaginacao() {
        // Given
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();
        
        Produto produto1 = new Produto();
        produto1.setId(id1);
        produto1.setNome("Produto 1");
        produto1.setPreco(new BigDecimal("100.00"));
        produto1.setAtivo(true);
        
        Produto produto2 = new Produto();
        produto2.setId(id2);
        produto2.setNome("Produto 2");
        produto2.setPreco(new BigDecimal("200.00"));
        produto2.setAtivo(true);
        
        List<Produto> produtos = Objects.requireNonNull(Arrays.asList(produto1, produto2));
        Pageable pageable = PageRequest.of(0, 20, Sort.by("nome").ascending());
        Page<Produto> page = new PageImpl<>(produtos, pageable, 2);
        
        // Mock deve aceitar qualquer Pageable com ordenação por nome
        when(repository.findByAtivo(eq(true), any(Pageable.class))).thenReturn(page);
        
        // When
        Page<ProdutoResponse> resultado = service.listar(true, pageable);
        
        // Then
        assertThat(resultado).isNotNull();
        assertThat(resultado.getContent()).hasSize(2);
        assertThat(resultado.getTotalElements()).isEqualTo(2);
        verify(repository).findByAtivo(eq(true), any(Pageable.class));
    }
    
    @Test
    @DisplayName("Deve buscar produto por ID com sucesso")
    void deveBuscarProdutoPorIdComSucesso() {
        // Given
        UUID produtoId = UUID.randomUUID();
        Produto produto = new Produto();
        produto.setId(produtoId);
        produto.setNome("Produto Teste");
        produto.setPreco(new BigDecimal("100.00"));
        produto.setAtivo(true);
        
        when(repository.findById(Objects.requireNonNull(produtoId))).thenReturn(Optional.of(Objects.requireNonNull(produto)));
        
        // When
        ProdutoResponse response = service.buscarPorId(produtoId);
        
        // Then
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(produtoId);
        assertThat(response.getNome()).isEqualTo("Produto Teste");
        verify(repository).findById(produtoId);
    }
    
    @Test
    @DisplayName("Deve lançar exceção quando produto não encontrado")
    void deveLancarExcecaoQuandoProdutoNaoEncontrado() {
        // Given
        UUID produtoId = UUID.randomUUID();
        when(repository.findById(Objects.requireNonNull(produtoId))).thenReturn(Optional.empty());
        
        // When & Then
        assertThatThrownBy(() -> service.buscarPorId(produtoId))
            .isInstanceOf(ProdutoNotFoundException.class);
        
        verify(repository).findById(produtoId);
    }
    
    @Test
    @DisplayName("Deve atualizar produto completo com PUT")
    void deveAtualizarProdutoCompletoComPut() {
        // Given
        UUID produtoId = UUID.randomUUID();
        Produto produtoExistente = new Produto();
        produtoExistente.setId(produtoId);
        produtoExistente.setNome("Produto Original");
        produtoExistente.setPreco(new BigDecimal("100.00"));
        produtoExistente.setQuantidadeEstoque(10);
        produtoExistente.setAtivo(true);
        
        ProdutoRequest updateRequest = new ProdutoRequest();
        updateRequest.setNome("Produto Atualizado");
        updateRequest.setPreco(new BigDecimal("150.00"));
        updateRequest.setQuantidadeEstoque(20);
        
        Produto produtoAtualizado = new Produto();
        produtoAtualizado.setId(produtoId);
        produtoAtualizado.setNome(updateRequest.getNome());
        produtoAtualizado.setPreco(updateRequest.getPreco());
        produtoAtualizado.setQuantidadeEstoque(updateRequest.getQuantidadeEstoque());
        produtoAtualizado.setAtivo(true);
        
        when(repository.findById(Objects.requireNonNull(produtoId))).thenReturn(Optional.of(Objects.requireNonNull(produtoExistente)));
        when(repository.existsByNome(updateRequest.getNome())).thenReturn(false);
        Produto produtoAtualizadoNonNull = Objects.requireNonNull(produtoAtualizado);
        when(repository.save(any(Produto.class))).thenReturn(produtoAtualizadoNonNull);
        
        // When
        ProdutoResponse response = service.atualizar(produtoId, updateRequest);
        
        // Then
        assertThat(response).isNotNull();
        assertThat(response.getNome()).isEqualTo("Produto Atualizado");
        assertThat(response.getPreco()).isEqualByComparingTo(new BigDecimal("150.00"));
        verify(repository).findById(produtoId);
        verify(repository).save(any(Produto.class));
    }
    
    @Test
    @DisplayName("Deve atualizar produto parcialmente com PATCH")
    void deveAtualizarProdutoParcialmenteComPatch() {
        // Given
        UUID produtoId = UUID.randomUUID();
        Produto produtoExistente = new Produto();
        produtoExistente.setId(produtoId);
        produtoExistente.setNome("Produto Original");
        produtoExistente.setPreco(new BigDecimal("100.00"));
        produtoExistente.setQuantidadeEstoque(10);
        produtoExistente.setAtivo(true);
        
        ProdutoPatchRequest patchRequest = new ProdutoPatchRequest();
        patchRequest.setQuantidadeEstoque(50); // Apenas atualizar estoque
        
        Produto produtoAtualizado = new Produto();
        produtoAtualizado.setId(produtoId);
        produtoAtualizado.setNome("Produto Original"); // Mantém nome original
        produtoAtualizado.setPreco(new BigDecimal("100.00")); // Mantém preço original
        produtoAtualizado.setQuantidadeEstoque(50); // Atualizado
        produtoAtualizado.setAtivo(true);
        
        when(repository.findById(Objects.requireNonNull(produtoId))).thenReturn(Optional.of(Objects.requireNonNull(produtoExistente)));
        when(repository.save(any(Produto.class))).thenReturn(Objects.requireNonNull(produtoAtualizado));
        
        // When
        ProdutoResponse response = service.atualizarParcial(produtoId, patchRequest);
        
        // Then
        assertThat(response).isNotNull();
        assertThat(response.getNome()).isEqualTo("Produto Original"); // Não mudou
        assertThat(response.getQuantidadeEstoque()).isEqualTo(50); // Atualizado
        verify(repository).findById(produtoId);
        verify(repository).save(any(Produto.class));
    }
    
    @Test
    @DisplayName("Deve lançar exceção ao atualizar com nome duplicado")
    void deveLancarExcecaoAoAtualizarComNomeDuplicado() {
        // Given
        UUID produtoId = UUID.randomUUID();
        Produto produtoExistente = new Produto();
        produtoExistente.setId(produtoId);
        produtoExistente.setNome("Produto A");
        
        ProdutoRequest duplicateRequest = new ProdutoRequest();
        duplicateRequest.setNome("Produto B"); // Nome que já existe
        
        when(repository.findById(Objects.requireNonNull(produtoId))).thenReturn(Optional.of(Objects.requireNonNull(produtoExistente)));
        when(repository.existsByNome("Produto B")).thenReturn(true);
        
        // When & Then
        assertThatThrownBy(() -> service.atualizar(produtoId, duplicateRequest))
            .isInstanceOf(ProdutoDuplicadoException.class);
        
        verify(repository).findById(produtoId);
        verify(repository, never()).save(any(Produto.class));
    }
    
    @Test
    @DisplayName("Deve desativar produto com sucesso")
    void deveDesativarProdutoComSucesso() {
        // Given
        UUID produtoId = UUID.randomUUID();
        Produto produto = new Produto();
        produto.setId(produtoId);
        produto.setNome("Produto Ativo");
        produto.setAtivo(true);
        
        UUID produtoIdNonNull = Objects.requireNonNull(produtoId);
        Produto produtoNonNull = Objects.requireNonNull(produto);
        when(repository.findById(produtoIdNonNull)).thenReturn(Optional.of(produtoNonNull));
        when(repository.save(any(Produto.class))).thenAnswer(invocation -> {
            Produto p = invocation.getArgument(0);
            p.setAtivo(false);
            return p;
        });
        
        // When
        service.desativar(produtoId);
        
        // Then
        verify(repository).findById(produtoId);
        verify(repository).save(any(Produto.class));
    }
    
    @Test
    @DisplayName("Deve lançar exceção ao desativar produto inexistente")
    void deveLancarExcecaoAoDesativarProdutoInexistente() {
        // Given
        UUID produtoId = UUID.randomUUID();
        when(repository.findById(Objects.requireNonNull(produtoId))).thenReturn(Optional.empty());
        
        // When & Then
        assertThatThrownBy(() -> service.desativar(produtoId))
            .isInstanceOf(ProdutoNotFoundException.class);
        
        verify(repository).findById(produtoId);
        verify(repository, never()).save(any(Produto.class));
    }
}
